---
description: Etapa 6 - IA: classificação e resumo
---

Adicione a IA no pacote `ia`, com Spring AI e a API do Claude:
- Interfaces separadas: `ClassificadorDeChamado` e `ResumidorDeChamado`.
- Ao abrir um chamado, classificar categoria e urgência com saída estruturada.
- A chamada à IA não pode impedir a abertura: com erro ou demora, o chamado fica como
  "aguardando classificação manual".
- Atendente pode corrigir a classificação e pedir um resumo do histórico.
- Modelo configurável por propriedade (padrão: um modelo Claude pequeno e barato);
  chave em `ANTHROPIC_API_KEY`.

Pronto quando: os testes usam uma IA simulada e cobrem sucesso, erro e resposta inválida.

Siga as regras do CLAUDE.md. Mostre o plano e espere minha aprovação antes de codar.
