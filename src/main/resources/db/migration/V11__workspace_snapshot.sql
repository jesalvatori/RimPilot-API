-- Unified persistence for the modern RimPilot workspace (customers, inquiries, quotes and orders).
-- This is a single-user local development MVP, not a multi-tenant production schema.
CREATE TABLE workspace_snapshots (
  id INTEGER PRIMARY KEY CHECK (id = 1),
  version BIGINT NOT NULL DEFAULT 1,
  payload JSONB NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
