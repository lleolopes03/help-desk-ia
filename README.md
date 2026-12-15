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

Se a porta 5432 já estiver em uso na sua máquina, mude `POSTGRES_PORT` e a porta em `DB_URL` no `.env`.

## Testes
```bash
cd backend
./mvnw verify
```
Os testes de integração usam Testcontainers, então o Docker precisa estar rodando.
O banco de teste é um container descartável e não usa o `.env`.
