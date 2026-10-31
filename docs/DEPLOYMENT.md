# Implantação

O `docker-compose.yml` é destinado a desenvolvimento e demonstração. Para produção:

1. publique imagens imutáveis após o CI;
2. use PostgreSQL gerenciado com backup/PITR para metadados;
3. injete segredos por secret manager;
4. aplique políticas de egress aos destinos autorizados;
5. execute uma réplica do worker por partição de fila;
6. exponha o frontend por HTTPS e mantenha a API privada;
7. monitore readiness, tempo de lote, rejeições e atraso de checkpoint.

Flyway aplica migrações antes de liberar o backend. Faça backup dos metadados antes de versões que alterem o schema.

