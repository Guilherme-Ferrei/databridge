# Segurança

- Senhas de usuários: BCrypt custo 12.
- Credenciais de bancos: AES-256-GCM com nonce aleatório e chave externa.
- JWT assinado; recursos sempre filtrados pelo proprietário autenticado.
- Identificadores SQL aceitam somente o conjunto validado e são escapados com a regra do driver.
- Valores usam `PreparedStatement`; transformações são um enum fechado.
- SSRF: resolução DNS e bloqueio de endereços locais/privados quando `ALLOW_PRIVATE_DATABASE_HOSTS=false`.
- SQLite confinado a `SQLITE_ROOT` e aberto como somente leitura.
- Timeouts de conexão/consulta, pools limitados e rede de dados interna no Compose.
- Respostas nunca incluem usuário/senha das conexões; logs sanitizam padrões de segredo.
- DDL só cria tabela quando `createDestination=true`; não há `DROP`/`TRUNCATE` no motor.

## Produção

Rotacione `JWT_SECRET` e `CREDENTIAL_ENCRYPTION_KEY`, use um cofre, habilite TLS, bloqueie egress por allowlist, desative hosts privados, configure rate limiting no gateway e centralize os logs de auditoria. O modo `demo` não é configuração de produção.

