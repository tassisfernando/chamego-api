# Build da API Spring Boot (Java 25) — otimizado para cold start no Render Free Tier
FROM eclipse-temurin:25-jdk-jammy AS build
WORKDIR /workspace

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw

# Baixa dependências em camada separada (cache do Docker)
RUN ./mvnw -B -q -DskipTests dependency:go-offline || true

COPY src ./src
RUN ./mvnw -B -DskipTests package \
    && cp target/chamego-api-*.jar /workspace/app.jar

# Extrai o fat JAR (layout Spring Boot 3.3+/4.x) — runtime sem descompactar nested JARs.
# Sem --layers: o AppCDS precisa do mesmo classpath do ENTRYPOINT (-jar application.jar).
# (CDS gerado no fat JAR + JarLauncher com layers costuma ser ignorado em runtime.)
RUN java -Djarmode=tools -jar /workspace/app.jar extract \
    --destination /workspace/application

# AppCDS: treina o archive com o JAR explodido + perfil local (H2, sem rede Supabase)
# e encerra após o ApplicationContext refrescar.
RUN SPRING_PROFILES_ACTIVE=local \
    java -XX:ArchiveClassesAtExit=/workspace/application/application.jsa \
    -Dspring.context.exit=onRefresh \
    -Dspring.jmx.enabled=false \
    -jar /workspace/application/application.jar

# Runtime enxuto
FROM eclipse-temurin:25-jre-jammy AS runtime
WORKDIR /application

RUN groupadd --system chamego \
    && useradd --system --gid chamego --home-dir /application --shell /usr/sbin/nologin chamego

COPY --from=build --chown=chamego:chamego /workspace/application/ ./

USER chamego
EXPOSE 8080

# Flags para 512 MB / ~0.1 vCPU (Render Free).
# spring.aot.enabled NÃO é usado: process-aot com perfil local (Flyway off / H2)
# divergiria do prod (Flyway on / Postgres) e poderia omitir beans críticos.
ENV JAVA_OPTS="-XX:+UseContainerSupport -Xms192m -Xmx384m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:CICompilerCount=1 -XX:+ExitOnOutOfMemoryError -XX:SharedArchiveFile=/application/application.jsa -Dspring.jmx.enabled=false -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /application/application.jar"]
