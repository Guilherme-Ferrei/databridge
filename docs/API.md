# API

Base: `/api`. Autenticação: `Authorization: Bearer <JWT>`.

| Método | Rota | Função |
|---|---|---|
| POST | `/auth/register` | Criar usuário |
| POST | `/auth/login` | Obter JWT |
| GET | `/auth/me` | Perfil atual |
| GET/POST | `/connections` | Listar/criar conexões |
| PUT/DELETE | `/connections/{id}` | Atualizar/excluir conexão própria |
| POST | `/connections/{id}/test` | Testar sem expor segredo |
| GET | `/connections/{id}/schema` | Introspectar catálogo |
| GET | `/connections/{id}/preview` | Prévia paginada |
| GET/POST | `/plans` | Listar/criar planos |
| POST | `/plans/{id}/simulate` | Dry run |
| GET | `/plans/{id}/preview` | Prévia transformada |
| POST | `/plans/{id}/execute` | Iniciar execução |
| GET | `/runs` e `/runs/{id}` | Histórico/progresso |
| POST | `/runs/{id}/cancel` | Solicitar cancelamento |
| POST | `/runs/{id}/resume` | Retomar checkpoint |

O contrato OpenAPI completo fica em `/v3/api-docs` e a UI em `/docs`.

