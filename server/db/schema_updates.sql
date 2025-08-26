-- Schema updates for Core System
-- This file contains additional tables to support the enterprise features
-- while maintaining backward compatibility

-- i18n Support
CREATE TABLE IF NOT EXISTS cvs_i18n_messages (
    id SERIAL PRIMARY KEY,
    message_key VARCHAR(255) NOT NULL,
    module VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    UNIQUE(message_key, module)
);

CREATE TABLE IF NOT EXISTS cvs_i18n_translations (
    id SERIAL PRIMARY KEY,
    message_id INTEGER REFERENCES cvs_i18n_messages(id),
    language_code VARCHAR(10) NOT NULL,
    translation TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    UNIQUE(message_id, language_code)
);

-- User and Role Management
CREATE TABLE IF NOT EXISTS cvs_users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    last_login TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS cvs_roles (
    id SERIAL PRIMARY KEY,
    role_code VARCHAR(50) NOT NULL UNIQUE,
    role_name VARCHAR(100) NOT NULL,
    description TEXT,
    is_system_role BOOLEAN DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE IF NOT EXISTS cvs_user_roles (
    user_id INTEGER REFERENCES cvs_users(id),
    role_id INTEGER REFERENCES cvs_roles(id),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_id)
);

-- Reference Data
CREATE TABLE IF NOT EXISTS cvs_countries (
    id SERIAL PRIMARY KEY,
    country_code VARCHAR(3) NOT NULL UNIQUE,
    country_name VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS cvs_states (
    id SERIAL PRIMARY KEY,
    country_id INTEGER REFERENCES cvs_countries(id),
    state_code VARCHAR(10) NOT NULL,
    state_name VARCHAR(100) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by VARCHAR(50),
    UNIQUE(country_id, state_code)
);

-- Dynamic Form Configuration
CREATE TABLE IF NOT EXISTS cvs_field_validations (
    id SERIAL PRIMARY KEY,
    field_id INTEGER REFERENCES cvs_config_fields(id),
    validation_type VARCHAR(50) NOT NULL, -- required, min, max, pattern, etc.
    validation_value TEXT,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS cvs_field_options (
    id SERIAL PRIMARY KEY,
    field_id INTEGER REFERENCES cvs_config_fields(id),
    option_value VARCHAR(100) NOT NULL,
    option_label VARCHAR(200) NOT NULL,
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(50)
);

-- Indexes for better performance
CREATE INDEX IF NOT EXISTS idx_cvs_pending_changes_status ON cvs_pending_changes(status);
CREATE INDEX IF NOT EXISTS idx_cvs_audit_logs_entity ON cvs_audit_logs(entity_type, entity_id);
CREATE INDEX IF NOT EXISTS idx_cvs_upload_batches_status ON cvs_upload_batches(status);
CREATE INDEX IF NOT EXISTS idx_cvs_users_username ON cvs_users(username);
CREATE INDEX IF NOT EXISTS idx_cvs_users_email ON cvs_users(email);
