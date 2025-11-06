-- Drop ticket_history table
DROP TABLE IF EXISTS ticket_history;

-- Create ticket_audit_log table with JSONB for old_value and new_value
CREATE TABLE ticket_audit_log (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    agent_id BIGINT,
    action_type VARCHAR(50) NOT NULL,
    old_value JSONB,
    new_value JSONB,
    comment_text TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

