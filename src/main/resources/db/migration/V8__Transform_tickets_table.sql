-- Rename status to ticket_status
ALTER TABLE tickets RENAME COLUMN status TO ticket_status;

-- Add new columns
ALTER TABLE tickets ADD COLUMN assigned_by VARCHAR(255);
ALTER TABLE tickets ADD COLUMN created_by VARCHAR(255);
ALTER TABLE tickets ADD COLUMN updated_by VARCHAR(255);
ALTER TABLE tickets ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT false;

-- Migrate data: convert is_active to is_deleted (invert the boolean)
UPDATE tickets SET is_deleted = NOT is_active;

-- Drop the old is_active column
ALTER TABLE tickets DROP COLUMN is_active;

-- Note: resolved_at and closed_at are kept as separate columns per ERD

