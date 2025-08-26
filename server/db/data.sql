-- Insert License
INSERT INTO cvs_licenses (license_key, organization_name, license_type, max_users, valid_from, valid_to, is_active)
VALUES ('CAPVEST-ENTERPRISE-2025', 'CapVest Financials', 'ENTERPRISE', 100, '2025-01-01', '2026-12-31', true)
ON CONFLICT (license_key) DO NOTHING;

-- Insert Sample Screen Configuration
WITH screen AS (
  INSERT INTO cvs_config_screens (screen_code, screen_name, description, is_active, created_by)
  VALUES ('CUSTOMER_MASTER', 'Customer Master', 'Customer management screen', true, 'system')
  RETURNING id
)
-- Insert fields for Customer Master
INSERT INTO cvs_config_fields (screen_id, field_code, field_label, field_type, is_required, display_order)
SELECT id, 'CUSTOMER_ID', 'Customer ID', 'text', true, 1 FROM cvs_config_screens WHERE screen_code = 'CUSTOMER_MASTER'
ON CONFLICT (screen_id, field_code) DO NOTHING;
