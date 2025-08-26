-- =============================================
-- Initial Reference Data Setup
-- =============================================

-- Insert System Admin User (password: Admin@123)
-- Note: In production, this should be set up through a secure installation process
WITH admin_user AS (
    INSERT INTO cvs_users (
        username, 
        email, 
        password_hash, 
        first_name, 
        last_name, 
        license_type_id,
        is_active,
        created_by,
        created_at
    )
    SELECT 
        'admin',
        'admin@capvestsystem.com',
        -- bcrypt hash for 'Admin@123' with cost 10
        '$2a$10$N9qo8uLOickgx2ZMRZoMy.3qtokr1p9z3pD2FCW4fIYqq4A0HlJjW',
        'System',
        'Administrator',
        (SELECT id FROM cvs_license_types WHERE code = 'AMC'),
        true,
        1,
        NOW()
    WHERE NOT EXISTS (SELECT 1 FROM cvs_users WHERE username = 'admin')
    RETURNING id
)
INSERT INTO cvs_user_roles (user_id, role_id, created_by)
SELECT 
    (SELECT id FROM admin_user),
    (SELECT id FROM cvs_roles WHERE code = 'ADMIN'),
    (SELECT id FROM admin_user)
WHERE NOT EXISTS (
    SELECT 1 FROM cvs_user_roles 
    WHERE user_id = (SELECT id FROM cvs_users WHERE username = 'admin')
);

-- Insert Sample Master Types
INSERT INTO cvs_master_types (code, name, description, table_name, is_active)
VALUES 
('COUNTRY', 'Country', 'Country master data', 'cvs_countries', true),
('STATE', 'State/Province', 'State or Province master data', 'cvs_states', true),
('CURRENCY', 'Currency', 'Currency master data', 'cvs_currencies', true),
('INVESTOR_TYPE', 'Investor Type', 'Types of investors', 'cvs_investor_types', true)
ON CONFLICT (code) DO NOTHING;

-- Insert Master Field Definitions for Country Master
WITH country_master AS (
    SELECT id FROM cvs_master_types WHERE code = 'COUNTRY'
)
INSERT INTO cvs_master_fields (master_type_id, field_name, field_label, field_type, is_required, is_unique, validation_rules, display_order, is_active)
SELECT 
    (SELECT id FROM country_master),
    data->>'field_name',
    data->>'field_label',
    data->>'field_type',
    (data->>'is_required')::boolean,
    (data->>'is_unique')::boolean,
    (data->'validation_rules')::jsonb,
    (data->>'display_order')::integer,
    true
FROM (
    SELECT jsonb_array_elements(
        '[
            {"field_name": "code", "field_label": "Country Code", "field_type": "text", "is_required": true, "is_unique": true, "display_order": 1, "validation_rules": {"minLength": 2, "maxLength": 3, "pattern": "^[A-Z]+$"}},
            {"field_name": "name", "field_label": "Country Name", "field_type": "text", "is_required": true, "is_unique": true, "display_order": 2, "validation_rules": {"minLength": 2, "maxLength": 100}},
            {"field_name": "is_active", "field_label": "Is Active", "field_type": "boolean", "is_required": true, "is_unique": false, "display_order": 3, "default_value": true}
        ]'::jsonb
    ) as data
) as fields
WHERE NOT EXISTS (SELECT 1 FROM cvs_master_fields WHERE master_type_id = (SELECT id FROM country_master));

-- Create the actual country table if it doesn't exist
DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_tables WHERE schemaname = 'public' AND tablename = 'cvs_countries') THEN
        CREATE TABLE cvs_countries (
            id SERIAL PRIMARY KEY,
            code VARCHAR(3) NOT NULL UNIQUE,
            name VARCHAR(100) NOT NULL,
            is_active BOOLEAN DEFAULT true,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            created_by INTEGER REFERENCES cvs_users(id),
            updated_at TIMESTAMP,
            updated_by INTEGER REFERENCES cvs_users(id),
            workflow_state_id INTEGER REFERENCES cvs_workflow_states(id) DEFAULT (SELECT id FROM cvs_workflow_states WHERE code = 'APPROVED')
        );
        
        -- Add audit trigger for countries table
        CREATE TRIGGER trg_countries_audit
        AFTER INSERT OR UPDATE OR DELETE ON cvs_countries
        FOR EACH ROW EXECUTE FUNCTION audit_trigger_func();
    END IF;
END $$;

-- Insert sample countries (if none exist)
INSERT INTO cvs_countries (code, name, is_active, created_by, workflow_state_id)
SELECT 
    data->>'code', 
    data->>'name', 
    true, 
    (SELECT id FROM cvs_users WHERE username = 'admin'),
    (SELECT id FROM cvs_workflow_states WHERE code = 'APPROVED')
FROM (
    SELECT jsonb_array_elements(
        '[
            {"code": "US", "name": "United States"},
            {"code": "UK", "name": "United Kingdom"},
            {"code": "IN", "name": "India"},
            {"code": "SG", "name": "Singapore"},
            {"code": "MY", "name": "Malaysia"}
        ]'::jsonb
    ) as data
) as countries
WHERE NOT EXISTS (SELECT 1 FROM cvs_countries);
