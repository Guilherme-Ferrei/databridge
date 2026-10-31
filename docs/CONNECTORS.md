# Conectores

| Banco | Origem | Destino | Schema | Prévia | Chaves/índices |
|---|---:|---:|---:|---:|---:|
| PostgreSQL | Sim | Sim | Sim | Sim | Sim |
| MySQL | Sim | Não | Sim | Sim | Sim |
| SQLite | Sim | Não | Sim (`main`) | Sim | Sim |

`DatabaseMetaData` fornece tabelas, colunas, tipos, PKs, FKs e índices. Contagens são consultas separadas com timeout. A prévia aplica `LIMIT/OFFSET`, limita a página a 100 registros e valida/escapa identificadores.

Origens recebem `Connection#setReadOnly(true)`. O SQLite abre com `mode=ro` e só aceita arquivos dentro de `SQLITE_ROOT`. Firebird e SQL Server podem implementar `DatabaseConnector`, mas não fazem parte do suporte atual.

