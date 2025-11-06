-- Create agent_group table
CREATE TABLE agent_group (
    id BIGSERIAL PRIMARY KEY,
    agent_id BIGINT NOT NULL,
    ticket_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by VARCHAR(255),
    is_deleted BOOLEAN NOT NULL DEFAULT false
);

-- Migrate data from expertise_types array to agent_group rows
-- Convert each expertise type in the array to a separate row in agent_group
INSERT INTO agent_group (agent_id, ticket_type, created_at, created_by, is_deleted)
SELECT 
    id as agent_id,
    unnest(expertise_types) as ticket_type,
    created_at,
    NULL as created_by,
    false as is_deleted
FROM agent
WHERE array_length(expertise_types, 1) > 0;

-- Drop the expertise_types array column from agent table
ALTER TABLE agent DROP COLUMN expertise_types;

