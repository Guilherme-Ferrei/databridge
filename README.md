# DataBridge

DataBridge é uma plataforma web para inspecionar, mapear, simular, executar e validar migrações entre bancos de dados. A implementação inicial aceita PostgreSQL, MySQL e SQLite como origem e PostgreSQL como destino. Origens são abertas como somente leitura e nenhuma incompatibilidade é descartada silenciosamente.

## Fluxo entregue

1. Cadastre-se ou use o usuário sintético da demonstração.
2. Teste conexões e examine schemas, tabelas, colunas, chaves, índices e amostras paginadas.
3. Selecione tabelas e mapeie colunas, tipos, defaults e transformações permitidas.
4. Execute um *dry run* que calcula volume, riscos, dependências e plano de execução sem tocar no destino.
5. Autorize a migração em lotes, acompanhe progresso, cancele ou retome pelo checkpoint.
6. Consulte o relatório com contagens, rejeições e divergências.

```mermaid
flowchart LR
  A[Origem somente leitura] --> B[Introspecção JDBC]
  B --> C[Mapeamento tipado]
  C --> D[Simulação]
  D -->|sem bloqueios| E[Motor em lotes]
  E --> F[(PostgreSQL destino)]
  E --> G[Checkpoint e auditoria]
  F --> H[Validação pós-migração]
```

## Stack

- Frontend: React 19, TypeScript, Vite, Tailwind CSS 4, componentes no padrão shadcn/ui, TanStack Query, React Hook Form e Zod.
- Backend: Java 21 LTS, Spring Boot, Spring Security, Spring Data JPA, Spring Batch, Flyway e OpenAPI.
- Dados: PostgreSQL 17 para metadados/destino, PostgreSQL/MySQL/SQLite como origens.
- Qualidade: JUnit, Testcontainers, Vitest, Testing Library, Playwright e GitHub Actions.

## Inicialização completa

Requisitos: Docker Engine com Compose v2.

```bash
cp .env.example .env
docker compose up --build --wait
```

Acesse <http://localhost:5174>. O perfil `demo` cria somente dados sintéticos locais:

- e-mail: `demo@databridge.local`
- senha: `DataBridgeDemo!2026`

Troque os valores padrão antes de usar o projeto fora de uma máquina de demonstração. O plano **Clientes ERP → Analytics** já está pronto para simular e executar uma migração real de PostgreSQL para PostgreSQL. Há também fontes MySQL e SQLite populadas.

## Desenvolvimento sem Docker

```bash
cd backend && mvn spring-boot:run
cd frontend && npm install && npm run dev
```

O frontend local usa <http://127.0.0.1:5174> e encaminha `/api` para `127.0.0.1:8080`. Para o backend, configure as variáveis de `.env.example` e um PostgreSQL de metadados.

## Validação

```bash
cd backend && mvn verify
cd frontend && npm run lint && npm test && npm run build
python -m pytest processing
docker compose config
```

Swagger: `http://localhost:5174/docs` quando acessado diretamente pelo backend em `http://localhost:8080/docs`. Consulte [API](docs/API.md), [arquitetura](docs/ARCHITECTURE.md), [conectores](docs/CONNECTORS.md) e [segurança](docs/SECURITY.md).

## Limites explícitos

- Não há rollback global depois de lotes confirmados; a retomada usa checkpoints e políticas idempotentes.
- Firebird e SQL Server são extensões arquiteturais, não bancos anunciados como suportados.
- A validação inicial compara contagens e rejeições; checksums de grande escala devem ser habilitados por conector quando o custo for aceitável.
- O modo demo permite hosts privados para alcançar os containers. Em produção, mantenha `ALLOW_PRIVATE_DATABASE_HOSTS=false` e controle egress na rede.

Licença: [MIT](LICENSE).


