ALTER TABLE users ADD COLUMN role VARCHAR(20) DEFAULT 'USER' NOT NULL;
ALTER TABLE users ADD CONSTRAINT ck_users_role CHECK (role IN ('USER', 'ADMIN'));
ALTER TABLE users ADD COLUMN phone_hash VARCHAR(64);

CREATE INDEX idx_users_phone_hash ON users (phone_hash);
CREATE INDEX idx_users_created_at_id ON users (created_at, id);
CREATE INDEX idx_users_updated_at_id ON users (updated_at, id);
CREATE INDEX idx_users_status_role_created_at ON users (status, role, created_at);
