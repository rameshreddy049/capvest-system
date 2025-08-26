-- Create workflow definition table
CREATE TABLE IF NOT EXISTS cvs_workflow_definitions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    entity_type VARCHAR(50) NOT NULL, -- e.g., 'USER', 'ROLE', 'TRANSACTION'
    is_active BOOLEAN NOT NULL DEFAULT true,
    requires_approval BOOLEAN NOT NULL DEFAULT true,
    min_approvals INT NOT NULL DEFAULT 1,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES cvs_users(id) ON DELETE SET NULL
);

-- Create workflow steps table
CREATE TABLE IF NOT EXISTS cvs_workflow_steps (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL,
    step_name VARCHAR(100) NOT NULL,
    step_order INT NOT NULL,
    role_id BIGINT NOT NULL,
    is_approval_required BOOLEAN NOT NULL DEFAULT true,
    can_edit BOOLEAN NOT NULL DEFAULT true,
    is_mandatory BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (workflow_id) REFERENCES cvs_workflow_definitions(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES cvs_roles(id) ON DELETE CASCADE,
    UNIQUE (workflow_id, step_order)
);

-- Create workflow instances table
CREATE TABLE IF NOT EXISTS cvs_workflow_instances (
    id BIGSERIAL PRIMARY KEY,
    workflow_id BIGINT NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL, -- ID of the entity being processed
    current_step_id BIGINT,
    status VARCHAR(20) NOT NULL, -- DRAFT, PENDING_APPROVAL, APPROVED, REJECTED, CANCELLED
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP WITH TIME ZONE,
    FOREIGN KEY (workflow_id) REFERENCES cvs_workflow_definitions(id) ON DELETE CASCADE,
    FOREIGN KEY (current_step_id) REFERENCES cvs_workflow_steps(id) ON DELETE SET NULL,
    FOREIGN KEY (created_by) REFERENCES cvs_users(id) ON DELETE SET NULL,
    UNIQUE (entity_type, entity_id)
);

-- Create workflow actions table
CREATE TABLE IF NOT EXISTS cvs_workflow_actions (
    id BIGSERIAL PRIMARY KEY,
    instance_id BIGINT NOT NULL,
    step_id BIGINT NOT NULL,
    action_type VARCHAR(20) NOT NULL, -- CREATE, UPDATE, APPROVE, REJECT, RETURN, CANCEL
    performed_by BIGINT NOT NULL,
    comments TEXT,
    action_data JSONB,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (instance_id) REFERENCES cvs_workflow_instances(id) ON DELETE CASCADE,
    FOREIGN KEY (step_id) REFERENCES cvs_workflow_steps(id) ON DELETE CASCADE,
    FOREIGN KEY (performed_by) REFERENCES cvs_users(id) ON DELETE SET NULL
);

-- Create workflow approvers table
CREATE TABLE IF NOT EXISTS cvs_workflow_approvers (
    id BIGSERIAL PRIMARY KEY,
    instance_id BIGINT NOT NULL,
    step_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL, -- PENDING, APPROVED, REJECTED, SKIPPED
    comments TEXT,
    action_date TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (instance_id) REFERENCES cvs_workflow_instances(id) ON DELETE CASCADE,
    FOREIGN KEY (step_id) REFERENCES cvs_workflow_steps(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES cvs_users(id) ON DELETE CASCADE,
    UNIQUE (instance_id, step_id, user_id)
);

-- Create audit trigger for workflow tables
CREATE OR REPLACE FUNCTION log_workflow_changes()
RETURNS TRIGGER AS $$
DECLARE
    v_old_data JSON;
    v_new_data JSON;
    v_user_id BIGINT;
    v_action VARCHAR(10);
    v_table_name TEXT;
    v_entity_type TEXT;
    v_entity_id BIGINT;
BEGIN
    -- Get the current user from the JWT token or default to system
    v_user_id := current_setting('jwt.claims.user_id', true)::BIGINT;
    
    -- Set action based on operation
    IF TG_OP = 'INSERT' THEN
        v_action := 'CREATE';
        v_old_data := '{}';
        v_new_data := row_to_json(NEW);
    ELSIF TG_OP = 'UPDATE' THEN
        v_action := 'UPDATE';
        v_old_data := row_to_json(OLD);
        v_new_data := row_to_json(NEW);
    ELSIF TG_OP = 'DELETE' THEN
        v_action := 'DELETE';
        v_old_data := row_to_json(OLD);
        v_new_data := '{}';
    END IF;
    
    -- Set table name and entity info
    v_table_name := TG_TABLE_NAME;
    
    -- For workflow instances, capture entity info
    IF TG_TABLE_NAME = 'cvs_workflow_instances' THEN
        IF TG_OP = 'DELETE' THEN
            v_entity_type := OLD.entity_type;
            v_entity_id := OLD.entity_id;
        ELSE
            v_entity_type := NEW.entity_type;
            v_entity_id := NEW.entity_id;
        END IF;
    ELSE
        v_entity_type := TG_TABLE_NAME;
        v_entity_id := NULL;
    END IF;
    
    -- Insert into audit log
    INSERT INTO cvs_audit_logs (
        table_name, 
        record_id, 
        action, 
        old_data, 
        new_data, 
        changed_by,
        entity_type,
        entity_id,
        ip_address,
        user_agent
    ) VALUES (
        v_table_name,
        CASE WHEN TG_OP = 'DELETE' THEN OLD.id::TEXT ELSE NEW.id::TEXT END,
        v_action,
        v_old_data,
        v_new_data,
        v_user_id,
        v_entity_type,
        v_entity_id,
        current_setting('app.current_ip_address', true)::INET,
        current_setting('app.user_agent', true)
    );
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Create triggers for workflow tables
CREATE TRIGGER workflow_definitions_audit
AFTER INSERT OR UPDATE OR DELETE ON cvs_workflow_definitions
FOR EACH ROW EXECUTE FUNCTION log_workflow_changes();

CREATE TRIGGER workflow_steps_audit
AFTER INSERT OR UPDATE OR DELETE ON cvs_workflow_steps
FOR EACH ROW EXECUTE FUNCTION log_workflow_changes();

CREATE TRIGGER workflow_instances_audit
AFTER INSERT OR UPDATE OR DELETE ON cvs_workflow_instances
FOR EACH ROW EXECUTE FUNCTION log_workflow_changes();

CREATE TRIGGER workflow_actions_audit
AFTER INSERT OR UPDATE OR DELETE ON cvs_workflow_actions
FOR EACH ROW EXECUTE FUNCTION log_workflow_changes();

CREATE TRIGGER workflow_approvers_audit
AFTER INSERT OR UPDATE OR DELETE ON cvs_workflow_approvers
FOR EACH ROW EXECUTE FUNCTION log_workflow_changes();

-- Create index for better performance
CREATE INDEX idx_workflow_instances_entity ON cvs_workflow_instances(entity_type, entity_id);
CREATE INDEX idx_workflow_instances_status ON cvs_workflow_instances(status);
CREATE INDEX idx_workflow_approvers_instance ON cvs_workflow_approvers(instance_id);
CREATE INDEX idx_workflow_approvers_user ON cvs_workflow_approvers(user_id, status);

-- Add comments to tables and columns
COMMENT ON TABLE cvs_workflow_definitions IS 'Stores workflow definitions for different entity types';
COMMENT ON TABLE cvs_workflow_steps IS 'Defines the steps and approvers for each workflow';
COMMENT ON TABLE cvs_workflow_instances IS 'Tracks instances of workflows for specific entities';
COMMENT ON TABLE cvs_workflow_actions IS 'Logs all actions taken on workflow instances';
COMMENT ON TABLE cvs_workflow_approvers IS 'Tracks approvers and their decisions for each workflow step';

-- Insert default workflow for user management
INSERT INTO cvs_workflow_definitions (name, description, entity_type, requires_approval, min_approvals, created_by)
VALUES (
    'User Management Workflow',
    'Default workflow for user management operations',
    'USER',
    true,
    1,
    (SELECT id FROM cvs_users WHERE username = 'admin' LIMIT 1)
);

-- Insert default steps for user management workflow
WITH workflow AS (
    SELECT id FROM cvs_workflow_definitions WHERE name = 'User Management Workflow' LIMIT 1
),
creator_role AS (
    SELECT id FROM cvs_roles WHERE name = 'CREATOR' LIMIT 1
),
checker_role AS (
    SELECT id FROM cvs_roles WHERE name = 'CHECKER' LIMIT 1
)
INSERT INTO cvs_workflow_steps (workflow_id, step_name, step_order, role_id, is_approval_required, can_edit, is_mandatory)
VALUES 
    ((SELECT id FROM workflow), 'Creation', 1, (SELECT id FROM creator_role), false, true, true),
    ((SELECT id FROM workflow), 'Approval', 2, (SELECT id FROM checker_role), true, false, true);
