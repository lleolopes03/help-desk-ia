---
description: Etapa 2 - Domínio de chamados
---

Crie o domínio em `chamado/domain`, ainda sem API:
- `Chamado` com título, descrição, categoria, urgência, status e datas.
- Status: ABERTO, EM_ATENDIMENTO, RESOLVIDO, FECHADO. Transições inválidas são recusadas
  pela própria entidade (sem setters públicos).
- Prazo de atendimento calculado pela urgência.
- Histórico de mudanças de status.

Pronto quando: testes unitários cobrem as transições válidas, as inválidas e os prazos.

Siga as regras do CLAUDE.md. Mostre o plano e espere minha aprovação antes de codar.
