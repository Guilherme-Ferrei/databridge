# Progresso verificável

## Implementado

- Autenticação JWT, perfis, isolamento por proprietário e auditoria.
- Credenciais AES-256-GCM sem retorno pela API.
- PostgreSQL/MySQL/SQLite como origens reais; PostgreSQL como destino.
- Teste de conexão, catálogo, chaves, FKs, índices, contagem e prévia paginada.
- Editor visual de tabelas/colunas, tipos, defaults e transformações permitidas.
- Simulação sem escrita, riscos bloqueantes e prévia transformada.
- Motor em lotes, transações por lote, políticas de duplicidade, checkpoint, retomada, cancelamento e progresso.
- Relatório pós-migração com contagens/rejeições.
- Dashboard e telas responsivas integradas à API.
- Compose com metadados, três origens, destino, backend e frontend.
- Seeds sintéticos e plano PostgreSQL → PostgreSQL executável.
- CI para Java/Testcontainers, Python, React, audit, Docker e Playwright.

## Evidências locais em 31/10/2026

- Backend: compilação Java 21 aprovada; testes unitários e integração SQLite aprovados.
- Testcontainers PostgreSQL: ignorado localmente porque o daemon Docker não está instalado/ativo; configurado para execução obrigatória no GitHub Actions Linux.
- Frontend: TypeScript/Vite build aprovado; Vitest 3/3; ESLint aprovado com um aviso não bloqueante de Fast Refresh.
- `npm audit --omit=dev`: 0 vulnerabilidades de produção.
- Python: testes incluídos; execução final registrada na entrega.

## Limitações conscientes

- Sem rollback global após commits parciais.
- Checksums extensivos ainda não são calculados para evitar leitura total duplicada; a API persiste contagens e rejeições.
- Firebird e SQL Server não implementados nem anunciados.
- O worker assíncrono está no processo da API nesta versão; escala horizontal requer fila distribuída e lock de execução.

