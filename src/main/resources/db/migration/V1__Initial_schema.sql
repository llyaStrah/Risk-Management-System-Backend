-- V1__Initial_schema.sql

-- Users and Roles
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE user_roles (
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Portfolios
CREATE TABLE portfolios (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    owner_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    total_value DECIMAL(15,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Assets
CREATE TABLE assets (
    id BIGSERIAL PRIMARY KEY,
    ticker VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    quantity DECIMAL(15,4),
    current_price DECIMAL(15,2),
    portfolio_id BIGINT REFERENCES portfolios(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Risks
CREATE TABLE risks (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    type VARCHAR(50) NOT NULL,
    level VARCHAR(50) NOT NULL,
    probability DECIMAL(5,4),
    impact DECIMAL(15,2),
    portfolio_id BIGINT REFERENCES portfolios(id) ON DELETE CASCADE,
    identified_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Simulations
CREATE TABLE simulations (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) NOT NULL,
    portfolio_id BIGINT REFERENCES portfolios(id) ON DELETE SET NULL,
    status VARCHAR(50) NOT NULL,
    iterations INTEGER,
    time_horizon INTEGER,
    confidence_level DECIMAL(5,4),
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Simulation Results
CREATE TABLE simulation_results (
    id BIGSERIAL PRIMARY KEY,
    simulation_id BIGINT REFERENCES simulations(id) ON DELETE CASCADE,
    var_95 DECIMAL(15,2),
    var_99 DECIMAL(15,2),
    cvar_95 DECIMAL(15,2),
    cvar_99 DECIMAL(15,2),
    expected_return DECIMAL(15,2),
    standard_deviation DECIMAL(15,2),
    sharpe_ratio DECIMAL(10,4),
    max_drawdown DECIMAL(15,2),
    result_data JSONB
);

-- Refresh Tokens
CREATE TABLE refresh_tokens (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    token VARCHAR(255) UNIQUE NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_portfolios_owner ON portfolios(owner_id);
CREATE INDEX idx_assets_portfolio ON assets(portfolio_id);
CREATE INDEX idx_risks_portfolio ON risks(portfolio_id);
CREATE INDEX idx_simulations_portfolio ON simulations(portfolio_id);
CREATE INDEX idx_simulations_status ON simulations(status);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens(user_id);

-- Insert default roles
INSERT INTO roles (name) VALUES ('ROLE_USER');
INSERT INTO roles (name) VALUES ('ROLE_ANALYST');
INSERT INTO roles (name) VALUES ('ROLE_ADMIN');
