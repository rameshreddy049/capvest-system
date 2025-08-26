-- Sample data for Core System
-- This file contains additional sample data for testing and development

-- Insert System Roles
INSERT INTO cvs_roles (role_code, role_name, description, is_system_role, created_at)
VALUES 
('SYS_ADMIN', 'System Administrator', 'Full system access', true, NOW()),
('MAKER', 'Data Entry', 'Can create and modify records', false, NOW()),
('CHECKER', 'Approver', 'Can approve or reject changes', false, NOW()),
('VIEWER', 'View Only', 'Read-only access', false, NOW())
ON CONFLICT (role_code) DO NOTHING;

-- Insert System Users (password is 'password123' hashed with bcrypt)
WITH admin_user AS (
    INSERT INTO cvs_users (username, email, password_hash, full_name, is_active, created_at)
    VALUES ('admin', 'admin@capvest.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'System Administrator', true, NOW())
    ON CONFLICT (username) DO NOTHING
    RETURNING id
)
-- Assign Admin role
INSERT INTO cvs_user_roles (user_id, role_id, created_at)
SELECT admin_user.id, r.id, NOW()
FROM admin_user, cvs_roles r 
WHERE r.role_code = 'SYS_ADMIN'
ON CONFLICT DO NOTHING;

-- Insert sample Maker user
WITH maker_user AS (
    INSERT INTO cvs_users (username, email, password_hash, full_name, is_active, created_at)
    VALUES ('maker1', 'maker1@capvest.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'John Maker', true, NOW())
    ON CONFLICT (username) DO NOTHING
    RETURNING id
)
-- Assign Maker role
INSERT INTO cvs_user_roles (user_id, role_id, created_at)
SELECT maker_user.id, r.id, NOW()
FROM maker_user, cvs_roles r 
WHERE r.role_code = 'MAKER'
ON CONFLICT DO NOTHING;

-- Insert sample Checker user
WITH checker_user AS (
    INSERT INTO cvs_users (username, email, password_hash, full_name, is_active, created_at)
    VALUES ('checker1', 'checker1@capvest.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Jane Checker', true, NOW())
    ON CONFLICT (username) DO NOTHING
    RETURNING id
)
-- Assign Checker role
INSERT INTO cvs_user_roles (user_id, role_id, created_at)
SELECT checker_user.id, r.id, NOW()
FROM checker_user, cvs_roles r 
WHERE r.role_code = 'CHECKER'
ON CONFLICT DO NOTHING;

-- Insert Sample Countries
INSERT INTO cvs_countries (country_code, country_name, is_active, created_by, created_at)
VALUES 
('US', 'United States', true, 'system', NOW()),
('GB', 'United Kingdom', true, 'system', NOW()),
('CA', 'Canada', true, 'system', NOW()),
('AU', 'Australia', true, 'system', NOW())
ON CONFLICT (country_code) DO NOTHING;

-- Insert Sample States for US
INSERT INTO cvs_states (country_id, state_code, state_name, is_active, created_by, created_at)
SELECT 
    c.id, 
    s.code, 
    s.name, 
    true, 
    'system', 
    NOW()
FROM 
    cvs_countries c,
    (VALUES 
        ('AL', 'Alabama'),
        ('AK', 'Alaska'),
        ('AZ', 'Arizona'),
        ('CA', 'California'),
        ('NY', 'New York'),
        ('TX', 'Texas')
    ) s(code, name)
WHERE 
    c.country_code = 'US'
ON CONFLICT (country_id, state_code) DO NOTHING;

-- Insert i18n Messages
INSERT INTO cvs_i18n_messages (message_key, module, description, created_at)
VALUES 
('login.title', 'AUTH', 'Login Page Title', NOW()),
('login.username', 'AUTH', 'Username Label', NOW()),
('login.password', 'AUTH', 'Password Label', NOW()),
('button.submit', 'COMMON', 'Submit Button', NOW()),
('button.cancel', 'COMMON', 'Cancel Button', NOW())
ON CONFLICT (message_key, module) DO NOTHING;

-- Insert English Translations
INSERT INTO cvs_i18n_translations (message_id, language_code, translation, created_at)
SELECT 
    m.id, 
    'en', 
    CASE 
        WHEN m.message_key = 'login.title' THEN 'Please Sign In'
        WHEN m.message_key = 'login.username' THEN 'Username'
        WHEN m.message_key = 'login.password' THEN 'Password'
        WHEN m.message_key = 'button.submit' THEN 'Submit'
        WHEN m.message_key = 'button.cancel' THEN 'Cancel'
    END,
    NOW()
FROM 
    cvs_i18n_messages m
WHERE 
    m.message_key IN ('login.title', 'login.username', 'login.password', 'button.submit', 'button.cancel')
ON CONFLICT (message_id, language_code) DO NOTHING;

-- Insert Spanish Translations
INSERT INTO cvs_i18n_translations (message_id, language_code, translation, created_at)
SELECT 
    m.id, 
    'es', 
    CASE 
        WHEN m.message_key = 'login.title' THEN 'Por favor inicie sesión'
        WHEN m.message_key = 'login.username' THEN 'Nombre de usuario'
        WHEN m.message_key = 'login.password' THEN 'Contraseña'
        WHEN m.message_key = 'button.submit' THEN 'Enviar'
        WHEN m.message_key = 'button.cancel' THEN 'Cancelar'
    END,
    NOW()
FROM 
    cvs_i18n_messages m
WHERE 
    m.message_key IN ('login.title', 'login.username', 'login.password', 'button.submit', 'button.cancel')
ON CONFLICT (message_id, language_code) DO NOTHING;
