# Help Desk com IA

Sistema de chamados para pequenas empresas. Projeto de portfólio: o autor precisa entender
e saber explicar cada decisão em entrevista.

## Stack
- Backend (`backend/`): Java 21, Spring Boot, Maven, Spring Data JPA, Flyway, PostgreSQL
- Frontend (`frontend/`): Angular, componentes standalone, TypeScript estrito
- IA: Spring AI com a API do Claude
- Testes: JUnit 5, Mockito, AssertJ, Testcontainers

## Arquitetura (backend)
Pacotes por funcionalidade (`chamado`, `usuario`, `ia`, `shared`), cada um com:
- `domain`: entidades e regras de negócio, sem depender de web
- `application`: casos de uso e interfaces (portas)
- `infrastructure`: banco, IA e outros serviços externos
- `api`: controllers e DTOs

As dependências apontam para o domínio. Anotações JPA nas entidades são aceitas, para evitar
classes duplicadas.

## SOLID
- S: cada classe tem um motivo para mudar. Um caso de uso por classe.
- O: regras que variam (ex.: prazo por urgência) usam polimorfismo ou mapa, não `if` em cadeia.
- L: implementações cumprem o contrato da interface, sem `UnsupportedOperationException`.
- I: interfaces pequenas, definidas pela necessidade de quem usa.
- D: casos de uso dependem de interfaces; detalhes ficam em `infrastructure`.

## Clean Code
- Nomes do domínio em português (`Chamado`, `abrirChamado`); sufixos técnicos em inglês
  (`ChamadoController`, `ChamadoRepository`).
- Métodos curtos, que fazem uma coisa. Sem números ou textos mágicos.
- Injeção por construtor. DTOs como `record`. Entidades nunca saem pela API.
- Validação na entrada; erros tratados em um `@RestControllerAdvice` com `ProblemDetail`.
- Comentários explicam o porquê, não o quê.
- Não criar abstração sem uso real. SOLID não justifica excesso de camadas.

## Segurança
- Segredos só em variáveis de ambiente. `.env` fica no `.gitignore`.
- Texto do usuário enviado à IA é dado, não instrução. A resposta da IA é validada antes do uso.

## Como trabalhar
- Fazer apenas a etapa pedida.
- Antes de escrever código, apresentar um plano curto e esperar aprovação.
- Regra de negócio nova vem com teste.
- Conferir as versões estáveis atuais das bibliotecas antes de adicioná-las.
- Ao terminar: rodar os testes, mostrar o resultado, explicar as principais decisões
  (e qual princípio se aplica) e sugerir a mensagem de commit. Não fazer commit sem pedido.
