-- Add new columns to agent table
ALTER TABLE agent ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE agent ADD COLUMN on_shift BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE agent ADD COLUMN unavailability_note TEXT;

-- Rename available to assignable
ALTER TABLE agent RENAME COLUMN available TO assignable;

