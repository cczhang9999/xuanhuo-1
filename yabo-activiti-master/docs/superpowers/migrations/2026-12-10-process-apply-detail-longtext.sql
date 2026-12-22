-- Required by the SSO temporary-permission application form, whose JSON detail exceeds 255 characters.
-- Widening preserves existing values.
ALTER TABLE process_apply MODIFY COLUMN detail LONGTEXT NULL;
