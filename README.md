# Help Desk com IA

Sistema de chamados para pequenas empresas, com apoio de IA para classificar e resumir chamados.
Projeto de portfólio.

## Stack
- **Backend** (`backend/`): Java 21, Spring Boot 4.2, Maven, Spring Data JPA, Flyway, PostgreSQL
- **Frontend** (`frontend/`): Angular (a partir da etapa 5)
- **IA**: Spring AI com a API do Claude (a partir da etapa 6)
- **Testes**: JUnit 5, Mockito, AssertJ, Testcontainers

## Pré-requisitos
JDK 21 ou superior e Docker em execução. O Maven vem pelo wrapper (`mvnw`).

## Como rodar
```bash
cp .env.example .env            # ajuste as senhas; o .env não vai para o git
docker compose up -d --wait     # sobe o PostgreSQL
cd backend
set -a && . ../.env && set +a   # exporta as variáveis (Bash); no PowerShell, defina DB_URL, DB_USER e DB_PASSWORD
./mvnw spring-boot:run
```
Verificação: `curl http://localhost:8080/actuator/health` deve devolver `{"status":"UP"}`.

## Autenticação e perfis
O login devolve um token JWT, que vai no header `Authorization: Bearer <token>`. No Swagger UI, clique em
**Authorize** e cole o token.

No `.env` são obrigatórios `JWT_SECRET` (mínimo de 32 caracteres; gere com `openssl rand -base64 48`).
`ADMIN_EMAIL` e `ADMIN_SENHA` são opcionais e criam o primeiro ADMIN na inicialização.
Sem `JWT_SECRET` a aplicação não sobe.

| Perfil | Pode |
|---|---|
| CLIENTE | abrir chamados e ver apenas os próprios |
| ATENDENTE | ver todos os chamados e mudar o status |
| ADMIN | tudo do atendente, mais criar usuários com qualquer perfil (`POST /usuarios`) |

`POST /auth/cadastro` cria sempre um CLIENTE. Sem token a resposta é `401`; com token sem permissão, `403`.

## API
Swagger UI: http://localhost:8080/swagger-ui.html (JSON em `/v3/api-docs`).

| Método e rota | Função |
|---|---|
| `POST /auth/cadastro`, `POST /auth/login` | cadastro de cliente e login (públicas) |
| `POST /chamados` | abre um chamado |
| `GET /chamados?status=&page=&size=` | lista com paginação e filtro por status |
| `GET /chamados/{id}` | detalha, com o histórico de status |
| `PATCH /chamados/{id}/status` | muda o status (`409` se a transição não for permitida) |

Os erros seguem o formato `ProblemDetail` (RFC 9457).



Se a porta 5432 já estiver em uso na sua máquina, mude `POSTGRES_PORT` e a porta em `DB_URL` no `.env`.

## Testes
```bash
cd backend
./mvnw verify
```
Os testes de integração usam Testcontainers, então o Docker precisa estar rodando.
O banco de teste é um container descartável e não usa o `.env`.
