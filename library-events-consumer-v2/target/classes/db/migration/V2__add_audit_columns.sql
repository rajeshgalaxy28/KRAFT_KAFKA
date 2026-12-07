-- V2__add_audit_columns.sql
-- Safer migration: add nullable audit columns, populate them for existing rows, then set NOT NULL

-- 1) Add nullable columns so the ALTER succeeds on non-empty tables
ALTER TABLE library_event
  ADD COLUMN created_at TIMESTAMP,
  ADD COLUMN updated_at TIMESTAMP;

-- 2) Populate existing rows with a sensible default (current timestamp)
UPDATE library_event SET created_at = now(), updated_at = now() WHERE created_at IS NULL OR updated_at IS NULL;

-- 3) Enforce NOT NULL constraint
ALTER TABLE library_event
  ALTER COLUMN created_at SET NOT NULL,
  ALTER COLUMN updated_at SET NOT NULL;

-- Repeat for book table
ALTER TABLE book
  ADD COLUMN created_at TIMESTAMP,
  ADD COLUMN updated_at TIMESTAMP;

UPDATE book SET created_at = now(), updated_at = now() WHERE created_at IS NULL OR updated_at IS NULL;

ALTER TABLE book
  ALTER COLUMN created_at SET NOT NULL,
  ALTER COLUMN updated_at SET NOT NULL;
