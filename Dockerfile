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
# --application-filename: sem isso o JAR fica com o nome do artefato Maven (ex.: chamego-api-0.0.1-SNAPSHOT.jar).
RUN java -Djarmode=tools -jar /workspace/app.jar extract \
    --destination /workspace/application \
    --application-filename application.jar \
    && test -f /workspace/application/application.jar

# AppCDS offline no build: perfil local = H2 em memória, Flyway desligado (sem Supabase/Postgres).
# spring.context.exit=onRefresh encerra após o contexto subir, sem precisar de rede.
RUN SPRING_PROFILES_ACTIVE=local \
    java -XX:ArchiveClassesAtExit=/workspace/application/application.jsa \
    -Dspring.context.exit=onRefresh \
    -Dspring.jmx.enabled=false \
    -Xms128m -Xmx384m \
    -jar /workspace/application/application.jar \
    && test -f /workspace/application/application.jsa

# Runtime enxuto
FROM eclipse-temurin:25-jre-jammy AS runtime
WORKDIR /application

RUN groupadd --system chamego \
    && useradd --system --gid chamego --home-dir /application --shell /usr/sbin/nologin chamego

COPY --from=build --chown=chamego:chamego /workspace/application/ ./

USER chamego
EXPOSE 8080

ENV JAVA_OPTS="-XX:+UseContainerSupport -Xms192m -Xmx384m -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:CICompilerCount=1 -XX:+ExitOnOutOfMemoryError -XX:SharedArchiveFile=/application/application.jsa -Dspring.jmx.enabled=false -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /application/application.jar"]