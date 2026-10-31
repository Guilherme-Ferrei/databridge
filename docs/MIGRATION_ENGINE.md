# Motor de migração

```mermaid
stateDiagram-v2
  [*] --> QUEUED
  QUEUED --> RUNNING
  RUNNING --> COMPLETED
  RUNNING --> COMPLETED_WITH_ERRORS
  RUNNING --> FAILED
  RUNNING --> CANCELLED
  FAILED --> QUEUED: retomar
  CANCELLED --> QUEUED: retomar
```

O motor lê páginas limitadas da origem, transforma cada linha, acumula rejeições e grava o lote com `PreparedStatement`. Cada lote possui commit próprio e checkpoint persistente. Cancelamento é cooperativo entre lotes.

Políticas de duplicidade:

- `FAIL`: interrompe no primeiro conflito do lote.
- `SKIP`: `ON CONFLICT DO NOTHING`.
- `UPSERT`: exige `conflictColumns` e atualiza os demais campos.

Não é prometido rollback global após commits parciais. A integridade referencial deve orientar a ordem das tabelas indicada no plano.

