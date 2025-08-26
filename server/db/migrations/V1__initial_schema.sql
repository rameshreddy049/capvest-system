-- Core Tables
CREATE TABLE IF NOT EXISTS cvs_license_types (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP,
    updated_by VARCHAR(100)
);

-- Users and Roles
CREATE TABLE IF NOT EXISTS cvs_roles (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cvs_users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    license_type_id INTEGER REFERENCES cvs_license_types(id),
    is_active BOOLEAN DEFAULT true,
    mfa_enabled BOOLEAN DEFAULT false,
    last_login_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    updated_at TIMESTAMP,
    updated_by INTEGER REFERENCES cvs_users(id)
);

CREATE TABLE IF NOT EXISTS cvs_user_roles (
    user_id INTEGER REFERENCES cvs_users(id),
    role_id INTEGER REFERENCES cvs_roles(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    PRIMARY KEY (user_id, role_id)
);

-- Maker-Checker Tables
CREATE TABLE IF NOT EXISTS cvs_workflow_states (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true
);

CREATE TABLE IF NOT EXISTS cvs_workflow_actions (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    from_state_id INTEGER REFERENCES cvs_workflow_states(id),
    to_state_id INTEGER REFERENCES cvs_workflow_states(id),
    is_active BOOLEAN DEFAULT true
);

-- Generic Master Tables
CREATE TABLE IF NOT EXISTS cvs_master_types (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    table_name VARCHAR(100) NOT NULL UNIQUE,
    is_active BOOLEAN DEFAULT true
);

CREATE TABLE IF NOT EXISTS cvs_master_fields (
    id SERIAL PRIMARY KEY,
    master_type_id INTEGER REFERENCES cvs_master_types(id),
    field_name VARCHAR(100) NOT NULL,
    field_label VARCHAR(100) NOT NULL,
    field_type VARCHAR(50) NOT NULL, -- text, number, date, select, etc.
    is_required BOOLEAN DEFAULT false,
    is_unique BOOLEAN DEFAULT false,
    validation_rules JSONB,
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    UNIQUE(master_type_id, field_name)
);

-- Audit Logs
CREATE TABLE IF NOT EXISTS cvs_audit_logs (
    id BIGSERIAL PRIMARY KEY,
    table_name VARCHAR(100) NOT NULL,
    record_id INTEGER NOT NULL,
    action VARCHAR(20) NOT NULL, -- CREATE, UPDATE, DELETE
    old_values JSONB,
    new_values JSONB,
    changed_by INTEGER REFERENCES cvs_users(id),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- File Upload Module
CREATE TABLE IF NOT EXISTS cvs_upload_batches (
    id BIGSERIAL PRIMARY KEY,
    batch_reference VARCHAR(50) NOT NULL UNIQUE,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL, -- UPLOADED, PROCESSING, COMPLETED, FAILED
    total_records INTEGER DEFAULT 0,
    success_count INTEGER DEFAULT 0,
    error_count INTEGER DEFAULT 0,
    created_by INTEGER REFERENCES cvs_users(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cvs_upload_staging (
    id BIGSERIAL PRIMARY KEY,
    batch_id BIGINT REFERENCES cvs_upload_batches(id),
    row_data JSONB NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, VALIDATED, ERROR
    validation_errors JSONB,
    processed_at TIMESTAMP,
    processed_by INTEGER REFERENCES cvs_users(id)
);

-- Add initial workflow states
INSERT INTO cvs_workflow_states (code, name, description) VALUES 
('DRAFT', 'Draft', 'Initial state for new records'),
('PENDING', 'Pending Approval', 'Awaiting checker approval'),
('APPROVED', 'Approved', 'Approved by checker'),
('REJECTED', 'Rejected', 'Rejected by checker'),
('REVERSED', 'Reversed', 'Transaction reversed'),
('DELETED', 'Deleted', 'Record marked as deleted')
ON CONFLICT (code) DO NOTHING;

-- Add initial roles
INSERT INTO cvs_roles (code, name, description) VALUES 
('ADMIN', 'Administrator', 'System administrator with full access'),
('MAKER', 'Maker', 'Can create and submit records for approval'),
('CHECKER', 'Checker', 'Can approve or reject records'),
('VIEWER', 'Viewer', 'Read-only access to the system')
ON CONFLICT (code) DO NOTHING;

-- Add initial license types
INSERT INTO cvs_license_types (code, name, description) VALUES 
('AMC', 'Asset Management Company', 'Licensed asset management company'),
('DISTRIBUTOR', 'Distributor', 'Licensed distributor'),
('TRANSFER_AGENT', 'Transfer Agent', 'Licensed transfer agent')
ON CONFLICT (code) DO NOTHING;
