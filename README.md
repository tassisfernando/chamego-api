# chamego-api

API REST da **Chamego** (velas artesanais) — Spring Boot, Java 25, arquitetura hexagonal, Flyway e PostgreSQL.

## Stack

| Camada | Tecnologia |
|--------|------------|
| Runtime | Java 25, Spring Boot 4.x |
| Persistência | Spring Data JPA / Hibernate, Flyway |
| Banco | PostgreSQL (produção: Supabase) |
| Auth | JWT (Spring Security) |
| E-mail | Resend HTTP API |
| Jobs | `@Scheduled` (fuso `America/Sao_Paulo`) |

## Deploy (produção)

| Serviço | Plataforma | Função |
|---------|------------|--------|
| API | **[Render](https://render.com)** | Serviço Web (Spring Boot) |
| Banco | **[Supabase](https://supabase.com)** | PostgreSQL gerenciado |
| E-mail | **[Resend](https://resend.com)** | Digest diário da proprietária |

Perfil Spring em produção: `SPRING_PROFILES_ACTIVE=prod` (ver `application-prod.yml`).

### Variáveis de ambiente (Render)

#### Banco e segurança

| Variável | Obrigatória | Descrição |
|----------|-------------|-----------|
| `DATABASE_URL` | sim | JDBC PostgreSQL (Supabase; pooler 6543 é reescrito para 5432 em runtime) |
| `DATABASE_USERNAME` | sim | Usuário do banco |
| `DATABASE_PASSWORD` | sim | Senha do banco |
| `JWT_SECRET` | sim | Segredo JWT (≥ 256 bits de entropia) |
| `JWT_EXPIRATION_MS` | não | Default `86400000` (24h) |
| `CORS_ALLOWED_ORIGINS` | sim* | Origens do frontend (ex.: URL da Vercel), separadas por vírgula |
| `PORT` | auto | Porta do Render |

\*Em produção, inclua a URL pública do app na Vercel.

#### Digest diário por e-mail (Resend)

| Variável | Obrigatória | Descrição |
|----------|-------------|-----------|
| `DIGEST_EMAIL_ENABLED` | não | Default `true`. Use `false` para pausar job e envios |
| `RESEND_API_KEY` | sim* | API key do Resend (`re_...`) |
| `OWNER_NOTIFICATION_EMAIL` | sim* | Destino (e-mail da Maressa) |
| `RESEND_FROM_EMAIL` | não | Remetente. Sem domínio próprio: `Chamego <onboarding@resend.dev>` (sandbox; só entrega para o e-mail da conta Resend) |
| `OWNER_NAME` | não | Nome no corpo do e-mail (default `Maressa`) |
| `CRON_SECRET` | sim** | Segredo compartilhado com o [cron-job.org](https://cron-job.org); header `X-Cron-Secret` no `POST` do digest |

\*Necessárias para entrega real. Sem key/destino, o conteúdo fica só no log da API.  
\*\*Obrigatório em produção no Render Free Tier (ver abaixo). Mapeia para `chamego.notificacao.digest.cron-secret`.

### E-mail diário às 7h (Render Free Tier + cron-job.org)

No plano gratuito do Render a API **dorme** após inatividade (~30–50 s de cold start). Um `@Scheduled` interno pode não rodar no horário, e um `POST` síncrono estoura o timeout de 30 s do cron externo.

**Arquitetura recomendada em produção (dois jobs no cron-job.org):**

1. Defina `CRON_SECRET` no Render (valor longo e aleatório).
2. **06:58** — job de *wake-up*: `GET /api/ping` (público, sem JWT, resposta `{"status":"ok"}`) para acordar o container antes do timeout do proxy do Render.
3. **07:00** — job do digest: `POST /api/notifications/daily-digest/trigger` com header `X-Cron-Secret` (sem `Authorization: Bearer`). Resposta **`202 Accepted`** e envio em background.
4. **Idempotência:** se o e-mail do dia já foi entregue com sucesso (`America/Sao_Paulo`), um segundo `POST` no mesmo dia retorna **`200 OK`** com `"Resumo diário de hoje já foi enviado."` (sem duplicar). Testes manuais no painel usam `?sync=true`; reenvio forçado: `?force=true`.
5. Com `CRON_SECRET` definido, o `@Scheduled` interno das 7h **não** dispara.

```mermaid
sequenceDiagram
    participant Cron as cron-job.org
    participant Render as API Render
    participant Resend as Resend
    Cron->>Render: 06:58 GET /api/ping
    Render-->>Cron: 200 ok
    Note over Render: cold start termina
    Cron->>Render: 07:00 POST daily-digest/trigger<br/>X-Cron-Secret
    Render-->>Cron: 202 Accepted
    Render->>Resend: HTTPS e-mail diário
```

#### Jobs no cron-job.org

| Job | URL | Método | Horário (`America/Sao_Paulo`) |
|-----|-----|--------|-------------------------------|
| Wake-up | `https://<sua-api>.onrender.com/api/ping` | `GET` | **06:58** |
| Digest | `https://<sua-api>.onrender.com/api/notifications/daily-digest/trigger` | `POST` | **07:00** |

| Campo (digest) | Valor |
|----------------|--------|
| Timeout | 30 s (padrão) |
| Cabeçalho | `X-Cron-Secret: <mesmo valor de CRON_SECRET no Render>` |
| `Authorization` | **Não configurar** |
| Query | Não usar `?sync=true` no cron; opcional `?force=true` só para reenvio manual |

No wake-up **não** é necessário `X-Cron-Secret`.

#### Conteúdo do digest

- Aniversariantes de **hoje**, **próximos (30 dias)** e **recentes (15 dias)**
- Entregas de **hoje** e **próximas (7 dias)**
- HTML artesanal (tabelas + CSS inline), telefone formatado, ID curto do pedido, botão WhatsApp (`wa.me`), badge de pagamento

#### Teste manual no painel

- `POST /api/notifications/daily-digest/trigger?sync=true` com **JWT** (botão **Testar e-mail diário** no dashboard)
- Resposta **`200 OK`** com `entreguePorEmail` no JSON

## Funcionalidades principais da API

- **Clientes** — cadastro, aniversário/cupom, ranking de quem mais compra
- **Pedidos / vendas** — orçamento ↔ venda, itens, descontos, data de entrega, pagamento (à vista/parcelado/entrada), status pago/pendente, status de entrega
- **Produtos** — velas e **kits** (composição N:N `kit_itens`, opcionais no pedido, baixa de estoque)
- **Insumos, produção, precificação, despesas, ferramentas**
- **Painéis** — aniversariantes e entregas agendadas
- **Financeiro** — resultado do período (receitas, custos, lucro)

## Perfis locais

| Perfil | Banco | Uso |
|--------|-------|-----|
| *(padrão)* | PostgreSQL | desenvolvimento com Postgres / espelho de produção |
| `local` | H2 em memória | API sem Postgres (Flyway off, DDL pelas entidades) |

### Rodar com H2

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=local"
```

- API: `http://localhost:8080`
- Console H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:chamego`
  - User: `sa` / senha vazia

### Rodar com PostgreSQL

```powershell
mvn spring-boot:run
```

Migrations em `src/main/resources/db/migration` (Flyway).

## Testes

```powershell
./mvnw test
```

Inclui unitários e IT de listagem paginada de pedidos com Kit (`PedidoListagemComKitIT`).

## Health

- `GET /actuator/health` (probes habilitados para o Render)
- Em produção o check de **DB está desligado** (`management.health.db.enabled=false`) para o Render marcar o serviço live sem esperar round-trip no Supabase
- No Render, use health check path `/actuator/health` (ou `/actuator/health/liveness`) e timeout generoso no primeiro deploy após cold start

## Cold start (Render Free Tier)

O `Dockerfile` e o perfil `prod` são otimizados para **512 MB RAM / ~0.1 vCPU**:

| Otimização | Efeito |
|------------|--------|
| Fat JAR **extraído** (`jarmode=tools extract --application-filename application.jar`) | Nome fixo do JAR + sem nested JARs no boot |
| **AppCDS** (`application.jsa`) gerado no build com o mesmo layout do runtime | Mapeia classes pré-linkadas; CDS do fat JAR + JarLauncher layered era ignorado |
| `-XX:TieredStopAtLevel=1`, `-XX:+UseSerialGC`, `-XX:CICompilerCount=1` | Menos CPU no JIT/GC durante a subida |
| `-Xms192m -Xmx384m` | Evita resize do heap; cabe no cgroup de 512 MB |
| `-Dspring.jmx.enabled=false` + `banner-mode=off` | Menos MBeans/I/O no boot |
| `spring.main.lazy-initialization=true` | Instantia só o mínimo até a porta abrir (`@Scheduled` / `@Async` ficam `@Lazy(false)`) |
| Hibernate `allow_jdbc_metadata_access=false` + dialeto explícito | Remove `DatabaseMetaData` remoto Render→Supabase |
| Hikari `minimum-idle=1`, `maximum-pool-size=5`, `initialization-fail-timeout=5000` | Uma conexão inicial, pool pequeno |
| Flyway `validate-on-migrate=false`, `clean-disabled=true` | Menos round-trips no histórico de schema |
| Warmup async após `ApplicationReadyEvent` | Primeira API call não paga todo o lazy-init do JPA |

**Spring AOT (`spring.aot.enabled`) não está ativo de propósito:** `process-aot` no build usaria o perfil `local` (H2, Flyway off) e poderia omitir beans do prod (Flyway/Postgres). AppCDS + lazy-init cobrem o ganho seguro sem esse risco.

### Variáveis úteis no Render

| Variável | Notas |
|----------|--------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `JAVA_OPTS` | Já definida no `Dockerfile`; só sobrescreva se souber o impacto no CDS/`-Xmx` |
| `JAVA_TOOL_OPTIONS` | Evite duplicar flags do `JAVA_OPTS` (pode conflitar com AppCDS) |

Após o deploy, confira nos logs: `Started ChamegoApiApplication in … seconds` e, se o CDS carregou, ausência de avisos `Shared archive file … invalid` / `CDS disabled`.
