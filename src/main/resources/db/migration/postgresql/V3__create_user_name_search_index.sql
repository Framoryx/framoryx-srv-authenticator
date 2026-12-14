CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_users_name_lower_trgm ON users USING gin (lower(name) gin_trgm_ops);
CREATE INDEX idx_users_name_id ON users (name, id);
