CREATE TABLE users (
  id UUID PRIMARY KEY, email VARCHAR(254) NOT NULL UNIQUE, name VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL, created_at TIMESTAMPTZ NOT NULL
);
CREATE TABLE database_connections (
  id UUID PRIMARY KEY, owner_id UUID NOT NULL REFERENCES users(id), name VARCHAR(120) NOT NULL,
  engine VARCHAR(20) NOT NULL, purpose VARCHAR(20) NOT NULL, host VARCHAR(255), port INTEGER,
  database_name VARCHAR(500) NOT NULL, username_encrypted VARCHAR(1000), password_encrypted VARCHAR(1000),
  ssl_enabled BOOLEAN NOT NULL DEFAULT FALSE, created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_connections_owner ON database_connections(owner_id);
CREATE TABLE migration_plans (
  id UUID PRIMARY KEY, owner_id UUID NOT NULL REFERENCES users(id), source_connection_id UUID NOT NULL REFERENCES database_connections(id),
  destination_connection_id UUID NOT NULL REFERENCES database_connections(id), name VARCHAR(160) NOT NULL,
  mapping_json TEXT NOT NULL, duplicate_policy VARCHAR(20) NOT NULL, batch_size INTEGER NOT NULL CHECK (batch_size BETWEEN 10 AND 10000),
  created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_plans_owner ON migration_plans(owner_id);
CREATE TABLE migration_runs (
  id UUID PRIMARY KEY, plan_id UUID NOT NULL REFERENCES migration_plans(id), status VARCHAR(30) NOT NULL,
  processed_records BIGINT NOT NULL DEFAULT 0, rejected_records BIGINT NOT NULL DEFAULT 0, checkpoint_offset BIGINT NOT NULL DEFAULT 0, checkpoint_table INTEGER NOT NULL DEFAULT 0,
  total_records BIGINT NOT NULL DEFAULT 0, started_at TIMESTAMPTZ, finished_at TIMESTAMPTZ,
  error_summary VARCHAR(2000), validation_json TEXT, cancel_requested BOOLEAN NOT NULL DEFAULT FALSE, version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_runs_plan ON migration_runs(plan_id);
CREATE TABLE audit_logs (
  id UUID PRIMARY KEY, actor_id UUID, action VARCHAR(80) NOT NULL, resource_type VARCHAR(80) NOT NULL,
  resource_id VARCHAR(80), details TEXT NOT NULL DEFAULT '{}', created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_audit_actor_created ON audit_logs(actor_id, created_at DESC);

