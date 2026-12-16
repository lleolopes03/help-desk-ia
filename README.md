# Help Desk com IA

Sistema de chamados para pequenas empresas, com apoio de IA para classificar e resumir chamados.
Projeto de portfólio.

## O problema
Em uma empresa pequena, o pedido de suporte costuma chegar por mensagem ou conversa de corredor: ninguém sabe
o que está aberto, o que é urgente ou o que já foi tentado. Aqui cada pedido vira um chamado com:

- **status** com transições controladas e histórico;
- **prazo de atendimento** calculado pela urgência;
- **categoria e urgência** sugeridas pela IA quando quem abre não informa;
- **resumo** do chamado e do histórico, para o atendente se situar rápido.

A IA é um apoio: se ela estiver fora do ar ou sem chave, o sistema continua funcionando.

## Telas
Capturas com dados fictícios, sem chave de IA configurada.

| Login | Novo chamado (cliente) |
|---|---|
| ![Tela de login](docs/imagens/login.png) | ![Formulário de novo chamado, com a opção de deixar a IA classificar](docs/imagens/novo-chamado.png) |

**Lista de chamados (atendente)**

![Lista de chamados com categoria, urgência, status e prazo](docs/imagens/lista.png)

**Detalhe do chamado (atendente)**

![Detalhe com correção de classificação, atendimento, resumo e histórico](docs/imagens/detalhe.png)

## Como rodar
Só é preciso o Docker.

```bash
git clone https://github.com/lleolopes03/help-desk-ia.git
cd help-desk-ia
docker compose up --build
```

- Aplicação: http://localhost:4200 (use "Criar conta" para entrar como cliente)
- Swagger UI: http://localhost:8080/swagger-ui.html

### Configuração (opcional)
Para ter um administrador e a IA, crie o `.env` antes de subir:

```bash
cp .env.example .env    # o .env não vai para o git
```

| Variável | Para quê | Sem ela |
|---|---|---|
| `ADMIN_EMAIL`, `ADMIN_SENHA` | criam o primeiro ADMIN | não há ADMIN nem atendentes: só o perfil CLIENTE |
| `JWT_SECRET` | assina os tokens (mínimo de 32 caracteres; `openssl rand -base64 48`) | o container gera um temporário, e os logins caem quando ele reinicia |
| `ANTHROPIC_API_KEY` | chave da API do Claude | nada é enviado à IA, e os chamados sem classificação aguardam um atendente |
| `IA_MODELO`, `IA_TIMEOUT` | modelo e tempo máximo de espera | `claude-haiku-5-5` e `PT10S` |
| `POSTGRES_PASSWORD` | senha do banco | senha de desenvolvimento, que está no `compose.yaml` |
| `FRONTEND_PORT`, `BACKEND_PORT`, `POSTGRES_PORT` | portas na sua máquina | 4200, 8080 e 55432 |

No `.env.example`, `ADMIN_SENHA` e `JWT_SECRET` vêm vazios de propósito: preencha a senha para criar o ADMIN.
Troque também a `POSTGRES_PASSWORD`, que é pública.
A senha do banco é gravada na primeira subida; para mudá-la depois, apague o volume com
`docker compose down -v` (isso apaga os dados).

Esta configuração é para rodar na própria máquina (portas presas em `127.0.0.1`, sem HTTPS), não para publicar.

## Arquitetura
```mermaid
flowchart LR
    navegador([Navegador])
    subgraph compose [Docker Compose]
        nginx["frontend<br/>nginx + Angular"]
        subgraph backend [backend - Spring Boot]
            api["api<br/>controllers e DTOs"]
            application["application<br/>casos de uso e interfaces"]
            domain["domain<br/>entidades e regras"]
            infra["infrastructure<br/>JPA e Spring AI"]
        end
        db[(PostgreSQL)]
    end
    claude([API do Claude])

    navegador --> nginx
    nginx -->|/auth, /chamados, /usuarios| api
    api --> application
    application --> domain
    infra -.implementa.-> application
    infra --> domain
    infra --> db
    infra --> claude
```

No código as dependências apontam para o domínio. O backend é dividido por funcionalidade (`chamado`, `usuario`,
`ia`, `shared`), e cada uma tem as camadas do desenho que precisa.

### Abertura de um chamado sem classificação
```mermaid
sequenceDiagram
    actor C as Cliente
    participant A as AbrirChamado
    participant IA as ClassificadorDeChamado
    participant R as ChamadoRepository
    C->>A: título e descrição
    A->>IA: classificar
    alt a IA responde com valores válidos
        IA-->>A: categoria e urgência
    else falha, demora ou resposta inválida
        IA-->>A: FalhaDaIaException
        Note over A: valores provisórios, AGUARDANDO_MANUAL
    end
    A->>R: salvar
    A-->>C: 201 com o chamado
```

### Status
```mermaid
stateDiagram-v2
    [*] --> ABERTO
    ABERTO --> EM_ATENDIMENTO
    EM_ATENDIMENTO --> RESOLVIDO
    RESOLVIDO --> FECHADO
    RESOLVIDO --> EM_ATENDIMENTO: solução não funcionou
    FECHADO --> [*]
```

## Decisões técnicas
| Decisão | Motivo | O que se perde |
|---|---|---|
| Um caso de uso por classe | cada classe muda por um motivo só (SRP) | mais arquivos |
| Casos de uso dependem de interfaces (`ChamadoRepository`, `ClassificadorDeChamado`) | dá para testar sem banco nem IA e trocar o fornecedor sem mexer na regra (DIP) | uma indireção a mais |
| Anotações JPA direto nas entidades | evita manter classes duplicadas e conversões | o domínio conhece o JPA |
| Transições e prazos declarados nos próprios enums | um status ou urgência nova muda um lugar só, sem `if` em cadeia (OCP) | regra configurável por cliente exigiria outro desenho |
| Flyway, com Hibernate em `validate` | o schema é versionado e revisável | toda mudança pede uma migração |
| JWT sem sessão no servidor | a API não guarda estado; por isso o CSRF fica desligado | não há como revogar um token antes de expirar (1 h) |
| Chamado de outro cliente responde `404` | não revela que o chamado existe | - |
| IA fora da transação e com tempo limite | a chamada é lenta e não pode segurar conexão do banco nem impedir a abertura | o chamado pode ficar para classificar à mão |
| Texto do usuário isolado como dado e resposta validada | reduz o risco de injeção de instrução; valor fora do enum é tratado como falha | - |
| nginx servindo o Angular e repassando a API | uma origem só, sem CORS | a lista de rotas da API está no `nginx.conf` e no `proxy.conf.js` |
| Imagens em dois estágios | a imagem final não leva código-fonte nem ferramentas de build | - |

## Perfis
| Perfil | Pode |
|---|---|
| CLIENTE | abrir chamados e ver apenas os próprios |
| ATENDENTE | ver todos, mudar o status, corrigir a classificação e gerar o resumo |
| ADMIN | tudo do atendente, mais criar usuários com qualquer perfil |

`POST /auth/cadastro` cria sempre um CLIENTE. Sem token a resposta é `401`; com token sem permissão, `403`.

## API
Para testar no Swagger UI, faça o login, clique em **Authorize** e cole o token.

| Método e rota | Função |
|---|---|
| `POST /auth/cadastro`, `POST /auth/login` | cadastro de cliente e login (públicas) |
| `POST /usuarios` | cria usuário com qualquer perfil (ADMIN) |
| `POST /chamados` | abre um chamado |
| `GET /chamados?status=&page=&size=` | lista com paginação e filtro por status |
| `GET /chamados/{id}` | detalha, com o histórico de status |
| `PATCH /chamados/{id}/status` | muda o status (`409` se a transição não for permitida) |
| `PATCH /chamados/{id}/classificacao` | corrige categoria e urgência |
| `POST /chamados/{id}/resumo` | gera o resumo (`503` se a IA estiver fora) |

Os erros seguem o formato `ProblemDetail` (RFC 9457).

## Desenvolvimento
Stack: Java 21, Spring Boot 4.2, Maven, Spring Data JPA, Flyway, PostgreSQL 17, Spring AI, Angular 21,
JUnit 5, Mockito, AssertJ, Testcontainers e Vitest.

Pré-requisitos: JDK 21 ou superior, Node 22.12 ou superior e Docker.

Crie o `.env` (acima) e preencha o `JWT_SECRET`, que fora do Docker é obrigatório. Se mudar `POSTGRES_PORT`,
ajuste também a porta em `DB_URL`. Depois:

```bash
docker compose up -d --wait postgres   # só o banco
cd backend
set -a && . ../.env && set +a          # exporta as variáveis (Bash); no PowerShell, defina-as à mão
./mvnw spring-boot:run
```
Em outro terminal:
```bash
cd frontend
npm ci          # use ci: o npm 11.4.x tem um bug que quebra o install com o erro "edgesOut"
npm start       # http://localhost:4200
```

## Testes
```bash
cd backend
./mvnw verify                  # precisa do Docker (Testcontainers)
cd ../frontend
npm test -- --watch=false
```
Os testes usam uma IA simulada: não precisam de chave nem de rede.

O GitHub Actions (`.github/workflows/ci.yml`) roda os testes do backend, os testes e o build do frontend
e sobe o `compose.yaml` sem `.env`.
