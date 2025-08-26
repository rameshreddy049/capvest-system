-- =============================================
-- Enhanced Configuration Tables
-- =============================================

-- UI Configuration Tables
CREATE TABLE IF NOT EXISTS cvs_ui_screens (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    route_path VARCHAR(255) NOT NULL,
    component_name VARCHAR(100),
    icon VARCHAR(50),
    display_order INTEGER DEFAULT 0,
    parent_screen_id INTEGER REFERENCES cvs_ui_screens(id),
    is_active BOOLEAN DEFAULT true,
    requires_authentication BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by INTEGER REFERENCES cvs_users(id)
);

-- Screen Permissions
CREATE TABLE IF NOT EXISTS cvs_screen_permissions (
    id SERIAL PRIMARY KEY,
    screen_id INTEGER NOT NULL REFERENCES cvs_ui_screens(id) ON DELETE CASCADE,
    role_id INTEGER NOT NULL REFERENCES cvs_roles(id) ON DELETE CASCADE,
    can_view BOOLEAN DEFAULT false,
    can_create BOOLEAN DEFAULT false,
    can_edit BOOLEAN DEFAULT false,
    can_delete BOOLEAN DEFAULT false,
    can_approve BOOLEAN DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by INTEGER REFERENCES cvs_users(id),
    UNIQUE(screen_id, role_id)
);

-- Dynamic Form Configuration
CREATE TABLE IF NOT EXISTS cvs_form_configs (
    id SERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    entity_type VARCHAR(50) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    default_layout JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by INTEGER REFERENCES cvs_users(id)
);

-- Form Fields Configuration
CREATE TABLE IF NOT EXISTS cvs_form_fields (
    id SERIAL PRIMARY KEY,
    form_config_id INTEGER NOT NULL REFERENCES cvs_form_configs(id) ON DELETE CASCADE,
    field_name VARCHAR(100) NOT NULL,
    field_label VARCHAR(100) NOT NULL,
    field_type VARCHAR(50) NOT NULL,
    data_type VARCHAR(50) NOT NULL,
    is_required BOOLEAN DEFAULT false,
    is_unique BOOLEAN DEFAULT false,
    default_value TEXT,
    validation_rules JSONB,
    display_order INTEGER DEFAULT 0,
    group_name VARCHAR(100),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by INTEGER REFERENCES cvs_users(id),
    UNIQUE(form_config_id, field_name)
);

-- Lookup Values
CREATE TABLE IF NOT EXISTS cvs_lookup_values (
    id SERIAL PRIMARY KEY,
    lookup_type VARCHAR(50) NOT NULL,
    lookup_code VARCHAR(50) NOT NULL,
    display_value VARCHAR(100) NOT NULL,
    description TEXT,
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    parent_lookup_id INTEGER REFERENCES cvs_lookup_values(id),
    metadata JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by INTEGER REFERENCES cvs_users(id),
    updated_at TIMESTAMP WITH TIME ZONE,
    updated_by INTEGER REFERENCES cvs_users(id),
    UNIQUE(lookup_type, lookup_code)
);

-- Enhanced File Upload Configuration
ALTER TABLE cvs_upload_batches 
    ADD COLUMN IF NOT EXISTS entity_type VARCHAR(50),
    ADD COLUMN IF NOT EXISTS config_id INTEGER,
    ADD COLUMN IF NOT EXISTS mapping_config JSONB;

-- Add indexes for better performance
CREATE INDEX IF NOT EXISTS idx_ui_screens_code ON cvs_ui_screens(code);
CREATE INDEX IF NOT EXISTS idx_ui_screens_route ON cvs_ui_screens(route_path);
CREATE INDEX IF NOT EXISTS idx_form_configs_entity ON cvs_form_configs(entity_type);
CREATE INDEX IF NOT EXISTS idx_form_fields_form ON cvs_form_fields(form_config_id);
CREATE INDEX IF NOT EXISTS idx_lookup_type_code ON cvs_lookup_values(lookup_type, lookup_code);

-- Add comments
COMMENT ON TABLE cvs_ui_screens IS 'Stores configuration for UI screens and navigation';
COMMENT ON TABLE cvs_screen_permissions IS 'Defines role-based permissions for UI screens';
COMMENT ON TABLE cvs_form_configs IS 'Stores configuration for dynamic forms';
COMMENT ON TABLE cvs_form_fields IS 'Defines fields for dynamic forms';
COMMENT ON TABLE cvs_lookup_values IS 'Stores lookup/reference data for dropdowns and other UI elements';
