-- Create audit trigger function if it doesn't exist
CREATE OR REPLACE FUNCTION audit_trigger_func()
RETURNS TRIGGER AS $$
DECLARE
    v_old_data JSONB;
    v_new_data JSONB;
    v_action TEXT;
    v_user_id INTEGER;
    v_table_name TEXT;
    v_record_id BIGINT;
BEGIN
    -- Get the current user ID from the session context or use NULL if not available
    BEGIN
        v_user_id := current_setting('app.current_user_id', true)::INTEGER;
    EXCEPTION WHEN OTHERS THEN
        v_user_id := NULL;
    END;

    -- Determine the action type
    IF TG_WHEN = 'AFTER' THEN
        IF TG_OP = 'INSERT' THEN
            v_action := 'CREATE';
            v_new_data := to_jsonb(NEW);
            v_record_id := NEW.id;
        ELSIF TG_OP = 'UPDATE' THEN
            v_action := 'UPDATE';
            v_old_data := to_jsonb(OLD);
            v_new_data := to_jsonb(NEW);
            v_record_id := NEW.id;
        ELSIF TG_OP = 'DELETE' THEN
            v_action := 'DELETE';
            v_old_data := to_jsonb(OLD);
            v_record_id := OLD.id;
        END IF;

        -- Get the table name
        v_table_name := TG_TABLE_SCHEMA || '.' || TG_TABLE_NAME;

        -- Insert the audit log
        INSERT INTO cvs_audit_logs (
            table_name,
            record_id,
            action,
            old_values,
            new_values,
            changed_by
        ) VALUES (
            v_table_name,
            v_record_id,
            v_action,
            v_old_data,
            v_new_data,
            v_user_id
        );
    END IF;

    -- For AFTER triggers, the return value is ignored
    RETURN NULL;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Create a function to set the current user ID in the session
CREATE OR REPLACE FUNCTION set_current_user(user_id INTEGER)
RETURNS VOID AS $$
BEGIN
    EXECUTE format('SET LOCAL app.current_user_id = %L', user_id::TEXT);
EXCEPTION WHEN OTHERS THEN
    -- Ignore errors if the setting doesn't exist (PostgreSQL < 9.6)
    NULL;
END;
$$ LANGUAGE plpgsql;
