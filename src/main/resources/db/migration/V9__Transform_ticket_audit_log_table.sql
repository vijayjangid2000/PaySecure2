-- Rename columns in ticket_audit_log table
ALTER TABLE ticket_audit_log RENAME COLUMN old_value TO previous_json;
ALTER TABLE ticket_audit_log RENAME COLUMN new_value TO current_json;
ALTER TABLE ticket_audit_log RENAME COLUMN comment_text TO message;

-- Add new columns
ALTER TABLE ticket_audit_log ADD COLUMN created_by VARCHAR(255);
ALTER TABLE ticket_audit_log ADD COLUMN updated_by VARCHAR(255);
ALTER TABLE ticket_audit_log ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT false;

-- Drop agent_id column (not in ERD)
ALTER TABLE ticket_audit_log DROP COLUMN IF EXISTS agent_id;

