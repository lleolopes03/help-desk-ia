---
description: Etapa 1 - Base do projeto
---

Crie a base do projeto:
- `git init`, `.gitignore` (Java, Node, IntelliJ, `.env`) e `README.md` inicial.
- `backend/`: Spring Boot com Maven Wrapper, compilando para Java 21. Dependências: web,
  validation, data-jpa, flyway, driver PostgreSQL, actuator e testes com Testcontainers.
- `compose.yaml` com PostgreSQL e um `.env.example`.

Pronto quando: a aplicação sobe, `/actuator/health` responde UP e os testes passam.

Siga as regras do CLAUDE.md. Mostre o plano e espere minha aprovação antes de codar.
