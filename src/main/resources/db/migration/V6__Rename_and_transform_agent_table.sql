-- Rename agents table to agent
ALTER TABLE agents RENAME TO agent;

-- Add new columns
ALTER TABLE agent ADD COLUMN resolved_ticket_count INT NOT NULL DEFAULT 0;
ALTER TABLE agent ADD COLUMN created_by VARCHAR(255);
ALTER TABLE agent ADD COLUMN updated_by VARCHAR(255);
ALTER TABLE agent ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT false;

-- Rename columns
ALTER TABLE agent RENAME COLUMN is_available TO available;
ALTER TABLE agent RENAME COLUMN max_concurrent_tickets TO max_active_tickets;

-- Migrate data: convert is_active to is_deleted (invert the boolean)
UPDATE agent SET is_deleted = NOT is_active;

-- Drop the old is_active column
ALTER TABLE agent DROP COLUMN is_active;

-- Note: expertise_types array will be migrated to agent_group table in V7
-- We'll drop it after migration in V7

