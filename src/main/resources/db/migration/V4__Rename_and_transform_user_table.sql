-- Rename users table to user
ALTER TABLE users RENAME TO "user";

-- Add new columns
ALTER TABLE "user" ADD COLUMN mobile VARCHAR(255);
ALTER TABLE "user" ADD COLUMN created_by VARCHAR(255);
ALTER TABLE "user" ADD COLUMN updated_by VARCHAR(255);
ALTER TABLE "user" ADD COLUMN is_deleted BOOLEAN NOT NULL DEFAULT false;

-- Migrate data: convert is_active to is_deleted (invert the boolean)
UPDATE "user" SET is_deleted = NOT is_active;

-- Drop the old is_active column
ALTER TABLE "user" DROP COLUMN is_active;

