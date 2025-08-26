-- Core Configuration Tables
CREATE TABLE IF NOT EXISTS cvs_config_screens (
    id SERIAL PRIMARY KEY,
    screen_code VARCHAR(50) NOT NULL UNIQUE,
    screen_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS cvs_config_fields (
    id SERIAL PRIMARY KEY,
    screen_id INTEGER REFERENCES cvs_config_screens(id),
    field_code VARCHAR(50) NOT NULL,
    field_label VARCHAR(100) NOT NULL,
    field_type VARCHAR(50) NOT NULL, -- text, number, date, select, etc.
    data_type VARCHAR(50), -- varchar, integer, decimal, etc.
    is_required BOOLEAN DEFAULT false,
    default_value TEXT,
    validation_rules JSONB,
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    UNIQUE(screen_id, field_code)
);

-- Maker-Checker Tables
CREATE TABLE IF NOT EXISTS cvs_pending_changes (
    id SERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL, -- e.g., 'CUSTOMER', 'INVESTMENT'
    entity_id VARCHAR(50), -- NULL for new records
    operation_type VARCHAR(20) NOT NULL, -- CREATE, UPDATE, DELETE
    change_data JSONB NOT NULL,
    status VARCHAR(20) DEFAULT 'DRAFT', -- DRAFT, PENDING, APPROVED, REJECTED
    maker_id VARCHAR(50) NOT NULL,
    maker_comments TEXT,
    checker_id VARCHAR(50),
    checker_comments TEXT,
    check_date TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

-- Upload Framework
CREATE TABLE IF NOT EXISTS cvs_upload_batches (
    id SERIAL PRIMARY KEY,
    batch_code VARCHAR(50) NOT NULL UNIQUE,
    entity_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) DEFAULT 'UPLOADED', -- UPLOADED, PROCESSING, COMPLETED, FAILED
    total_records INTEGER DEFAULT 0,
    success_count INTEGER DEFAULT 0,
    error_count INTEGER DEFAULT 0,
    error_file_path TEXT,
    uploaded_by VARCHAR(50) NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cvs_upload_errors (
    id SERIAL PRIMARY KEY,
    batch_id INTEGER REFERENCES cvs_upload_batches(id),
    row_number INTEGER NOT NULL,
    field_name VARCHAR(100),
    error_message TEXT NOT NULL,
    error_data JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Audit Trail
CREATE TABLE IF NOT EXISTS cvs_audit_logs (
    id SERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    entity_id VARCHAR(50) NOT NULL,
    operation VARCHAR(20) NOT NULL, -- CREATE, UPDATE, DELETE, APPROVE, REJECT
    changed_by VARCHAR(50) NOT NULL,
    changed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    old_values JSONB,
    new_values JSONB,
    ip_address VARCHAR(50),
    user_agent TEXT
);

-- License Management
CREATE TABLE IF NOT EXISTS cvs_licenses (
    id SERIAL PRIMARY KEY,
    license_key VARCHAR(100) NOT NULL UNIQUE,
    organization_name VARCHAR(200) NOT NULL,
    license_type VARCHAR(50) NOT NULL,
    max_users INTEGER DEFAULT 5,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    is_active BOOLEAN DEFAULT true,
    features JSONB DEFAULT '{}'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);
