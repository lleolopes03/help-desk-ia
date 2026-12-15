# Roteiro do Help Desk com IA

## Antes de começar
1. No IntelliJ, abra a pasta `D:\leandro_sistemas\helpdesk-ia`.
2. Abra o terminal do IntelliJ e rode `claude`. O `CLAUDE.md` é lido automaticamente.
3. Deixe o Docker Desktop aberto.

## Etapas
Digite o comando no Claude Code, leia o plano, aprove, teste e só então faça o commit.

| Comando | O que cria | Assunto para entrevista |
|---|---|---|
| `/etapa-01` | Base do projeto e banco | Estrutura, Docker |
| `/etapa-02` | Domínio de chamados | Regras de negócio, encapsulamento |
| `/etapa-03` | API REST | Camadas, DTOs, inversão de dependência |
| `/etapa-04` | Login e perfis | JWT, autorização |
| `/etapa-05` | Frontend Angular | Componentes, serviços, guards |
| `/etapa-06` | IA | Integração resiliente, interfaces |
| `/etapa-07` | Docker, CI e README | Entrega |

## Ao fim de cada etapa
1. Rode `/revisar` e peça as correções que fizerem sentido.
2. Rode a aplicação e teste você mesmo.
3. Peça o commit.
4. Digite `/clear` antes da próxima etapa.

Opcional, depois da etapa 7: respostas baseadas em documentos (RAG com pgvector) e
publicação online.
