# Contribuindo

1. Crie uma branch a partir de `main` usando `feature/`, `fix/` ou `docs/`.
2. Nunca use bancos reais de produção em testes. Adicione somente fixtures sintéticas.
3. Preserve a origem como somente leitura e valide identificadores antes de compor SQL.
4. Execute `mvn verify`, `npm run lint`, `npm test` e `npm run build`.
5. Use Conventional Commits e descreva riscos, migrações Flyway e evidências de teste no PR.

Segredos, dumps, `.env`, bancos SQLite e artefatos de build não devem ser versionados.

