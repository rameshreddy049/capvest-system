-- =============================================
-- Initial Configuration Data
-- =============================================

-- Insert default UI screens
WITH admin_user AS (
    SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1
),
screens AS (
    INSERT INTO cvs_ui_screens (
        code, name, description, route_path, component_name, icon, display_order, is_active, requires_authentication, created_by
    ) VALUES 
    ('DASHBOARD', 'Dashboard', 'Main dashboard', '/dashboard', 'Dashboard', 'dashboard', 1, true, true, (SELECT id FROM admin_user)),
    ('USER_MANAGEMENT', 'User Management', 'Manage system users', '/users', 'UserManagement', 'users', 2, true, true, (SELECT id FROM admin_user)),
    ('ROLE_MANAGEMENT', 'Role Management', 'Manage user roles and permissions', '/roles', 'RoleManagement', 'shield', 3, true, true, (SELECT id FROM admin_user)),
    ('WORKFLOW_MANAGEMENT', 'Workflow Management', 'Manage workflow definitions', '/workflows', 'WorkflowManagement', 'workflow', 4, true, true, (SELECT id FROM admin_user)),
    ('AUDIT_LOGS', 'Audit Logs', 'View system audit logs', '/audit-logs', 'AuditLogs', 'file-text', 5, true, true, (SELECT id FROM admin_user)),
    ('CONFIGURATION', 'Configuration', 'System configuration', '/configuration', 'Configuration', 'settings', 6, true, true, (SELECT id FROM admin_user)),
    ('FILE_UPLOAD', 'File Upload', 'Upload and process files', '/file-upload', 'FileUpload', 'upload', 7, true, true, (SELECT id FROM admin_user)),
    ('REPORTS', 'Reports', 'Generate and view reports', '/reports', 'Reports', 'bar-chart-2', 8, true, true, (SELECT id FROM admin_user))
    ON CONFLICT (code) DO NOTHING
    RETURNING id, code
),
-- Insert screen permissions for admin role
admin_role AS (
    SELECT id FROM cvs_roles WHERE code = 'ADMIN' LIMIT 1
)
INSERT INTO cvs_screen_permissions (
    screen_id, role_id, can_view, can_create, can_edit, can_delete, can_approve, created_by
)
SELECT 
    s.id, 
    (SELECT id FROM admin_role), 
    true, true, true, true, true,
    (SELECT id FROM admin_user)
FROM screens s
ON CONFLICT (screen_id, role_id) DO NOTHING;

-- Insert default form configurations
WITH admin_user AS (
    SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1
),
user_form AS (
    INSERT INTO cvs_form_configs (
        code, name, description, entity_type, is_active, created_by
    ) VALUES (
        'USER_FORM', 'User Form', 'Form for creating/editing users', 'USER', true, (SELECT id FROM admin_user)
    )
    RETURNING id
)
-- Insert fields for user form
INSERT INTO cvs_form_fields (
    form_config_id, field_name, field_label, field_type, data_type, is_required, 
    is_unique, display_order, group_name, is_active, created_by, validation_rules
)
VALUES 
((SELECT id FROM user_form), 'username', 'Username', 'text', 'string', true, true, 1, 'basic', true, (SELECT id FROM admin_user), '{"minLength": 3, "maxLength": 50, "pattern": "^[a-zA-Z0-9_]+$"}'::jsonb),
((SELECT id FROM user_form), 'email', 'Email', 'email', 'string', true, true, 2, 'basic', true, (SELECT id FROM admin_user), '{"pattern": "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"}'::jsonb),
((SELECT id FROM user_form), 'firstName', 'First Name', 'text', 'string', true, false, 3, 'personal', true, (SELECT id FROM admin_user), '{"minLength": 2, "maxLength": 100}'::jsonb),
((SELECT id FROM user_form), 'lastName', 'Last Name', 'text', 'string', true, false, 4, 'personal', true, (SELECT id FROM admin_user), '{"minLength": 2, "maxLength": 100}'::jsonb),
((SELECT id FROM user_form), 'licenseTypeId', 'License Type', 'select', 'integer', true, false, 5, 'professional', true, (SELECT id FROM admin_user), NULL),
((SELECT id FROM user_form), 'isActive', 'Active', 'checkbox', 'boolean', false, false, 6, 'status', true, (SELECT id FROM admin_user), NULL);

-- Insert common lookup values
INSERT INTO cvs_lookup_values (
    lookup_type, lookup_code, display_value, description, display_order, is_active, created_by
) VALUES 
-- Status values
('STATUS', 'ACTIVE', 'Active', 'Active status', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('STATUS', 'INACTIVE', 'Inactive', 'Inactive status', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('STATUS', 'PENDING', 'Pending', 'Pending status', 3, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
-- Boolean values
('BOOLEAN', 'YES', 'Yes', 'Yes/True', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('BOOLEAN', 'NO', 'No', 'No/False', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
-- File upload status
('UPLOAD_STATUS', 'UPLOADED', 'Uploaded', 'File has been uploaded', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('UPLOAD_STATUS', 'PROCESSING', 'Processing', 'File is being processed', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('UPLOAD_STATUS', 'COMPLETED', 'Completed', 'File processing completed', 3, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('UPLOAD_STATUS', 'FAILED', 'Failed', 'File processing failed', 4, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
-- Workflow status
('WORKFLOW_STATUS', 'DRAFT', 'Draft', 'Workflow in draft state', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('WORKFLOW_STATUS', 'PENDING', 'Pending', 'Pending approval', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('WORKFLOW_STATUS', 'APPROVED', 'Approved', 'Approved', 3, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('WORKFLOW_STATUS', 'REJECTED', 'Rejected', 'Rejected', 4, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('WORKFLOW_STATUS', 'REVERSED', 'Reversed', 'Reversed', 5, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
-- Action types
('ACTION_TYPE', 'CREATE', 'Create', 'Create action', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('ACTION_TYPE', 'UPDATE', 'Update', 'Update action', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('ACTION_TYPE', 'DELETE', 'Delete', 'Delete action', 3, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('ACTION_TYPE', 'APPROVE', 'Approve', 'Approve action', 4, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('ACTION_TYPE', 'REJECT', 'Reject', 'Reject action', 5, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
-- Field types for dynamic forms
('FIELD_TYPE', 'TEXT', 'Text', 'Single line text input', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'TEXTAREA', 'Text Area', 'Multi-line text input', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'NUMBER', 'Number', 'Numeric input', 3, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'EMAIL', 'Email', 'Email input', 4, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'PASSWORD', 'Password', 'Password input', 5, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'DATE', 'Date', 'Date picker', 6, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'DATETIME', 'Date & Time', 'Date and time picker', 7, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'SELECT', 'Dropdown', 'Single select dropdown', 8, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'MULTI_SELECT', 'Multi-Select', 'Multi-select dropdown', 9, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'CHECKBOX', 'Checkbox', 'Single checkbox', 10, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'RADIO', 'Radio Buttons', 'Radio button group', 11, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('FIELD_TYPE', 'FILE', 'File Upload', 'File upload control', 12, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
-- Data types for form fields
('DATA_TYPE', 'STRING', 'String', 'Text data', 1, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('DATA_TYPE', 'INTEGER', 'Integer', 'Whole numbers', 2, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('DATA_TYPE', 'DECIMAL', 'Decimal', 'Decimal numbers', 3, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('DATA_TYPE', 'BOOLEAN', 'Boolean', 'True/False', 4, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('DATA_TYPE', 'DATE', 'Date', 'Date only', 5, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('DATA_TYPE', 'DATETIME', 'Date & Time', 'Date and time', 6, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)),
('DATA_TYPE', 'JSON', 'JSON', 'JSON data', 7, true, (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1))
ON CONFLICT (lookup_type, lookup_code) DO NOTHING;
