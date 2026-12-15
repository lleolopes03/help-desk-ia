# Help Desk com IA

Sistema de chamados para pequenas empresas, com apoio de IA para classificar e resumir chamados.
Projeto de portfólio.

## Stack
- **Backend** (`backend/`): Java 21, Spring Boot 4.2, Maven, Spring Data JPA, Flyway, PostgreSQL
- **Frontend** (`frontend/`): Angular 21, componentes standalone, TypeScript estrito
- **IA**: Spring AI com a API do Claude (a partir da etapa 6)
- **Testes**: JUnit 5, Mockito, AssertJ, Testcontainers

## Pré-requisitos
JDK 21 ou superior, Docker em execução e Node 22.12 ou superior (para o frontend). O Maven vem pelo wrapper (`mvnw`).

## Como rodar
```bash
cp .env.example .env            # ajuste as senhas; o .env não vai para o git
docker compose up -d --wait     # sobe o PostgreSQL
cd backend
set -a && . ../.env && set +a   # exporta as variáveis (Bash); no PowerShell, defina DB_URL, DB_USER e DB_PASSWORD
./mvnw spring-boot:run
```
Verificação: `curl http://localhost:8080/actuator/health` deve devolver `{"status":"UP"}`.

### Frontend
Com o banco e o backend rodando:
```bash
cd frontend
npm ci          # instala exatamente as versões do package-lock.json
npm start       # http://localhost:4200
```
Use `npm ci` (e não `npm install`): o npm 11.4.x tem um bug que quebra o `install` com o erro "edgesOut".

O `ng serve` encaminha `/auth`, `/chamados` e `/usuarios` para o backend em `localhost:8080` (`proxy.conf.js`),
então não há CORS em desenvolvimento. Para criar o primeiro usuário use "Criar conta" na tela de login, ou entre com
`ADMIN_EMAIL` e `ADMIN_SENHA` do `.env`. Um ADMIN cria atendentes em "Novo usuário".

Testes do frontend: `npm test`.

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

## IA (classificação e resumo)
Ao abrir um chamado **sem categoria ou urgência**, a IA (Claude, via Spring AI) sugere os dois. O que a pessoa
informar vale mais que a sugestão. Se a IA falhar ou demorar, o chamado abre do mesmo jeito, com valores
provisórios e `origemClassificacao = AGUARDANDO_MANUAL`; um atendente corrige em `PATCH /chamados/{id}/classificacao`.
O atendente também gera o resumo do chamado e do histórico em `POST /chamados/{id}/resumo` (503 se a IA estiver fora).

| Variável | Para quê | Padrão |
|---|---|---|
| `ANTHROPIC_API_KEY` | Chave da API do Claude | sem chave: os chamados ficam aguardando classificação manual |
| `IA_MODELO` | Modelo usado | `claude-haiku-5-5` (pequeno e barato) |
| `IA_TIMEOUT` | Tempo máximo de espera pela IA | `PT10S` |

O texto do chamado vai ao modelo como dado entre marcas, nunca como instrução, e a resposta é validada antes do uso.
Os testes usam uma IA simulada: não precisam de chave nem de rede.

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
./mvnw verify      # backend
cd ../frontend
npm test -- --watch=false      # frontend
```
Os testes de integração usam Testcontainers, então o Docker precisa estar rodando.
O banco de teste é um container descartável e não usa o `.env`.
