CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE,
    phone VARCHAR(50) UNIQUE,
    username VARCHAR(100) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    avatar_url TEXT,
    timezone VARCHAR(64) NOT NULL DEFAULT 'Asia/Shanghai',
    locale VARCHAR(16) NOT NULL DEFAULT 'zh-CN',
    currency VARCHAR(8) NOT NULL DEFAULT 'CNY',
    last_login_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE organizations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(150) UNIQUE,
    owner_user_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(30) NOT NULL,
    default_locale VARCHAR(16) NOT NULL DEFAULT 'zh-CN',
    default_currency VARCHAR(8) NOT NULL DEFAULT 'CNY',
    timezone VARCHAR(64) NOT NULL DEFAULT 'Asia/Shanghai',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE organization_members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    user_id UUID NOT NULL REFERENCES users(id),
    role VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    joined_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_organization_member UNIQUE (organization_id, user_id)
);

CREATE TABLE ledgers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    type VARCHAR(30) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    base_currency VARCHAR(8) NOT NULL,
    status VARCHAR(30) NOT NULL,
    visibility VARCHAR(30) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ledger_members (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ledger_id UUID NOT NULL REFERENCES ledgers(id),
    user_id UUID NOT NULL REFERENCES users(id),
    role VARCHAR(30) NOT NULL,
    can_view_reports BOOLEAN NOT NULL DEFAULT TRUE,
    can_create_transactions BOOLEAN NOT NULL DEFAULT FALSE,
    can_edit_transactions BOOLEAN NOT NULL DEFAULT FALSE,
    can_delete_transactions BOOLEAN NOT NULL DEFAULT FALSE,
    can_manage_budgets BOOLEAN NOT NULL DEFAULT FALSE,
    can_manage_reminders BOOLEAN NOT NULL DEFAULT FALSE,
    can_manage_members BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ledger_member UNIQUE (ledger_id, user_id)
);

CREATE TABLE accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ledger_id UUID NOT NULL REFERENCES ledgers(id),
    name VARCHAR(150) NOT NULL,
    type VARCHAR(30) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    balance NUMERIC(20, 8) NOT NULL DEFAULT 0,
    initial_balance NUMERIC(20, 8) NOT NULL DEFAULT 0,
    is_archived BOOLEAN NOT NULL DEFAULT FALSE,
    external_ref VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ledger_id UUID NOT NULL REFERENCES ledgers(id),
    parent_id UUID REFERENCES categories(id),
    type VARCHAR(30) NOT NULL,
    code VARCHAR(100) NOT NULL,
    name VARCHAR(120) NOT NULL,
    color VARCHAR(20),
    icon VARCHAR(50),
    sort_order INT NOT NULL DEFAULT 0,
    is_system BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_category_code UNIQUE (ledger_id, code)
);

CREATE TABLE budgets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ledger_id UUID NOT NULL REFERENCES ledgers(id),
    name VARCHAR(150) NOT NULL,
    period_type VARCHAR(30) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    currency VARCHAR(8) NOT NULL,
    total_limit NUMERIC(20, 8),
    status VARCHAR(30) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE budget_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    budget_id UUID NOT NULL REFERENCES budgets(id),
    category_id UUID REFERENCES categories(id),
    account_id UUID REFERENCES accounts(id),
    limit_amount NUMERIC(20, 8) NOT NULL,
    warning_threshold_percent NUMERIC(5, 2) NOT NULL DEFAULT 80,
    critical_threshold_percent NUMERIC(5, 2) NOT NULL DEFAULT 100,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ledger_id UUID NOT NULL REFERENCES ledgers(id),
    account_id UUID NOT NULL REFERENCES accounts(id),
    counterparty_account_id UUID REFERENCES accounts(id),
    category_id UUID REFERENCES categories(id),
    type VARCHAR(30) NOT NULL,
    direction VARCHAR(20) NOT NULL,
    amount NUMERIC(20, 8) NOT NULL,
    currency VARCHAR(8) NOT NULL,
    exchange_rate NUMERIC(20, 8),
    base_amount NUMERIC(20, 8) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    merchant_name VARCHAR(200),
    occurred_at TIMESTAMP NOT NULL,
    booked_at TIMESTAMP NOT NULL,
    source VARCHAR(50) NOT NULL,
    source_channel VARCHAR(50),
    idempotency_key VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    updated_by UUID REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP
);

CREATE TABLE notification_channels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    type VARCHAR(30) NOT NULL,
    name VARCHAR(120) NOT NULL,
    status VARCHAR(30) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    config_json TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reminders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ledger_id UUID NOT NULL REFERENCES ledgers(id),
    creator_user_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(200) NOT NULL,
    content TEXT,
    type VARCHAR(30) NOT NULL,
    priority VARCHAR(20) NOT NULL DEFAULT 'normal',
    timezone VARCHAR(64) NOT NULL,
    status VARCHAR(30) NOT NULL,
    starts_at TIMESTAMP,
    next_run_at TIMESTAMP,
    last_run_at TIMESTAMP,
    last_success_at TIMESTAMP,
    completed_at TIMESTAMP,
    source VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reminder_schedules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reminder_id UUID NOT NULL REFERENCES reminders(id),
    schedule_type VARCHAR(30) NOT NULL,
    run_at TIMESTAMP,
    interval_value INT,
    interval_unit VARCHAR(20),
    cron_expr VARCHAR(120),
    days_of_week VARCHAR(50),
    day_of_month INT,
    time_of_day VARCHAR(8),
    repeat_until TIMESTAMP,
    max_occurrences INT,
    occurrence_count INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reminder_targets (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reminder_id UUID NOT NULL REFERENCES reminders(id),
    user_id UUID REFERENCES users(id),
    channel_id UUID NOT NULL REFERENCES notification_channels(id),
    target_type VARCHAR(30) NOT NULL,
    is_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE reminder_deliveries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reminder_id UUID NOT NULL REFERENCES reminders(id),
    scheduled_at TIMESTAMP NOT NULL,
    sent_at TIMESTAMP,
    status VARCHAR(30) NOT NULL,
    provider VARCHAR(50) NOT NULL,
    provider_message_id VARCHAR(255),
    failure_reason TEXT,
    retry_count INT NOT NULL DEFAULT 0,
    idempotency_key VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_reminder_delivery UNIQUE (reminder_id, scheduled_at, provider)
);

CREATE TABLE ai_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    ledger_id UUID REFERENCES ledgers(id),
    provider VARCHAR(50) NOT NULL,
    model VARCHAR(100) NOT NULL,
    scene VARCHAR(50) NOT NULL,
    input_text TEXT NOT NULL,
    output_text TEXT,
    status VARCHAR(30) NOT NULL,
    token_in INT,
    token_out INT,
    cost_amount NUMERIC(20, 8),
    currency VARCHAR(8),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ai_tool_calls (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ai_request_id UUID NOT NULL REFERENCES ai_requests(id),
    tool_name VARCHAR(120) NOT NULL,
    request_json TEXT NOT NULL,
    response_json TEXT,
    status VARCHAR(30) NOT NULL,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_user_id UUID REFERENCES users(id),
    actor_type VARCHAR(30) NOT NULL,
    resource_type VARCHAR(50) NOT NULL,
    resource_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    before_json TEXT,
    after_json TEXT,
    request_id VARCHAR(100),
    source_ip VARCHAR(64),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outbox_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(100) NOT NULL,
    aggregate_type VARCHAR(50) NOT NULL,
    aggregate_id UUID NOT NULL,
    payload_json TEXT NOT NULL,
    status VARCHAR(30) NOT NULL,
    retry_count INT NOT NULL DEFAULT 0,
    next_retry_at TIMESTAMP,
    last_error TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE dead_letter_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    source_event_id UUID NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload_json TEXT NOT NULL,
    failure_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE idempotency_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    scope VARCHAR(100) NOT NULL,
    key_hash VARCHAR(255) NOT NULL,
    response_body TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    CONSTRAINT uk_idempotency_scope_hash UNIQUE (scope, key_hash)
);

CREATE INDEX idx_transactions_ledger_occurred_at ON transactions (ledger_id, occurred_at DESC);
CREATE INDEX idx_transactions_account_occurred_at ON transactions (account_id, occurred_at DESC);
CREATE INDEX idx_transactions_category_occurred_at ON transactions (category_id, occurred_at DESC);
CREATE INDEX idx_transactions_idempotency ON transactions (idempotency_key);
CREATE INDEX idx_reminders_status_next_run_at ON reminders (status, next_run_at);
CREATE INDEX idx_outbox_status_next_retry_at ON outbox_events (status, next_retry_at);
CREATE INDEX idx_organizations_owner ON organizations (owner_user_id);

INSERT INTO users (id, email, username, password_hash, status, display_name)
VALUES (
    '00000000-0000-0000-0000-000000000001',
    'admin@clawledger.local',
    'admin',
    '$2b$12$4JC..LYF74fHyVOsNctEPOWMTDudU0Pdp5kD.a3kZBnBzAgXdbZwq',
    'active',
    'ClawLedger Admin'
);

INSERT INTO organizations (id, type, name, slug, owner_user_id, status)
VALUES (
    '10000000-0000-0000-0000-000000000001',
    'personal',
    'Admin Workspace',
    'admin-workspace',
    '00000000-0000-0000-0000-000000000001',
    'active'
);

INSERT INTO organization_members (organization_id, user_id, role, status, joined_at)
VALUES (
    '10000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000001',
    'owner',
    'active',
    CURRENT_TIMESTAMP
);

INSERT INTO ledgers (id, organization_id, type, name, base_currency, status, visibility, created_by)
VALUES (
    '20000000-0000-0000-0000-000000000001',
    '10000000-0000-0000-0000-000000000001',
    'personal',
    'Default Ledger',
    'CNY',
    'active',
    'private',
    '00000000-0000-0000-0000-000000000001'
);

INSERT INTO ledger_members (
    ledger_id, user_id, role, can_view_reports, can_create_transactions, can_edit_transactions,
    can_delete_transactions, can_manage_budgets, can_manage_reminders, can_manage_members
) VALUES (
    '20000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000001',
    'owner',
    TRUE, TRUE, TRUE, TRUE, TRUE, TRUE, TRUE
);

INSERT INTO accounts (id, ledger_id, name, type, currency, balance, initial_balance)
VALUES (
    '30000000-0000-0000-0000-000000000001',
    '20000000-0000-0000-0000-000000000001',
    'Cash',
    'cash',
    'CNY',
    0,
    0
);

INSERT INTO categories (id, ledger_id, type, code, name, is_system)
VALUES
('40000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 'expense', 'dining', 'Dining', TRUE),
('40000000-0000-0000-0000-000000000002', '20000000-0000-0000-0000-000000000001', 'expense', 'transport', 'Transport', TRUE),
('40000000-0000-0000-0000-000000000003', '20000000-0000-0000-0000-000000000001', 'income', 'salary', 'Salary', TRUE),
('40000000-0000-0000-0000-000000000004', '20000000-0000-0000-0000-000000000001', 'expense', 'rent', 'Rent', TRUE);
