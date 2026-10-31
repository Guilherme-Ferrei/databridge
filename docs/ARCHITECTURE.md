# Arquitetura

## Visão geral

```mermaid
flowchart TB
  UI[React/Vite] -->|JWT + REST| API[Spring Boot API]
  API --> META[(PostgreSQL metadados)]
  API --> REG[Connector Registry]
  REG --> PG[(PostgreSQL origem)]
  REG --> MY[(MySQL origem)]
  REG --> SQ[(SQLite origem)]
  API --> SIM[Simulation Service]
  API --> ENG[Migration Engine]
  ENG --> DEST[(PostgreSQL destino)]
  ENG --> META
```

O domínio separa conexões, planos e execuções. `DatabaseConnector` é a porta extensível; implementações JDBC cuidam de URL, sessão somente leitura e metadados. O serviço de simulação valida o contrato sem abrir transação de escrita. O motor processa um plano persistido, lote a lote, e atualiza o checkpoint depois do commit.

## Fronteiras

- **Control plane:** API, frontend e banco de metadados.
- **Data plane:** conectores e bancos locais isolados na rede `data` do Compose.
- **Credenciais:** cifradas antes da persistência e materializadas apenas ao abrir a conexão.
- **Transformações:** enum fechado; não existe `eval`, script SQL livre ou execução arbitrária.

## Consistência

Cada lote usa uma transação no destino. Após o commit, a execução salva `checkpoint_table` e `checkpoint_offset`. Uma queda entre commit e checkpoint pode repetir o lote; por isso `SKIP`/`UPSERT` são recomendados para retomada idempotente. `FAIL` preserva a falha para análise.

