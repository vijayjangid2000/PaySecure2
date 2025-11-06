-- Add new columns to transactions table
ALTER TABLE transactions ADD COLUMN transaction_id VARCHAR(255);
ALTER TABLE transactions ADD COLUMN status VARCHAR(50);
ALTER TABLE transactions ADD COLUMN is_refund BOOLEAN NOT NULL DEFAULT false;
ALTER TABLE transactions ADD COLUMN created_by VARCHAR(255);
ALTER TABLE transactions ADD COLUMN updated_by VARCHAR(255);
ALTER TABLE transactions ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT false;

-- Rename note to exception_message
ALTER TABLE transactions RENAME COLUMN note TO exception_message;

-- Migrate data: convert is_active to is_deleted (invert the boolean)
UPDATE transactions SET is_deleted = NOT is_active;

-- Drop the old is_active column
ALTER TABLE transactions DROP COLUMN is_active;

