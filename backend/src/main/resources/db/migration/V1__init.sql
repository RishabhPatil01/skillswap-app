-- SkillSwap initial schema (core tables; Hibernate ddl-auto=update reconciles the rest in dev).
-- For production, set ddl-auto=validate after generating a full migration from this schema.
CREATE TABLE IF NOT EXISTS users (
 id BIGSERIAL PRIMARY KEY, full_name VARCHAR(255), email VARCHAR(255) UNIQUE NOT NULL,
 password_hash VARCHAR(255), role VARCHAR(50), email_verified BOOLEAN DEFAULT FALSE,
 college_name VARCHAR(255), bio VARCHAR(1000), verification_status VARCHAR(50),
 failed_attempts INT DEFAULT 0, locked_until TIMESTAMPTZ, created_at TIMESTAMPTZ);
CREATE TABLE IF NOT EXISTS wallets (
 id BIGSERIAL PRIMARY KEY, user_id BIGINT UNIQUE REFERENCES users(id),
 balance INT DEFAULT 0, total_earned INT DEFAULT 0, total_spent INT DEFAULT 0, version BIGINT DEFAULT 0);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
