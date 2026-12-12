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

\*Necessárias para entrega real. Sem key/destino, o conteúdo fica só no log da API.

### Job das 7h

- Cron: `0 0 7 * * *`, zone `America/Sao_Paulo`
- Conteúdo: aniversariantes de **hoje**, **próximos (30 dias)** e **recentes (15 dias)**; entregas de **hoje** e **próximas (7 dias)**
- HTML artesanal (layout table + CSS inline), telefone formatado, ID curto do pedido, botão WhatsApp (`wa.me`), badge de pagamento
- Teste manual: `POST /api/notifications/daily-digest/trigger` (botão **Testar e-mail diário** no painel)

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
