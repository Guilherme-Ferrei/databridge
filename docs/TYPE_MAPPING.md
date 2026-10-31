# Mapeamento de tipos e transformações

Tipos de destino permitidos: `VARCHAR`, `TEXT`, `INTEGER`, `BIGINT`, `NUMERIC`, `DECIMAL`, `FLOAT`, `DOUBLE PRECISION`, `BOOLEAN`, `DATE`, `TIME`, `TIMESTAMP`, `TIMESTAMPTZ`, `UUID`, `JSONB` e `BYTEA`.

A simulação sinaliza colunas ausentes, tipos não suportados, possível truncamento e incompatibilidade de nulabilidade. Conversões inválidas geram rejeição explícita; não retornam `null` silenciosamente.

Transformações permitidas: trim, maiúsculas, minúsculas, substituição, concatenação, separação, formato de data, normalização booleana, normalização numérica e default para nulo. Os argumentos são dados, nunca código.

