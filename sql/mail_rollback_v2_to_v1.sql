-- Run only after stopping mail writes and restoring the V1 application.
-- This loses updated_at history written after migration. Restore a backup if
-- the migration changed any other mail data or exact history must be retained.
ALTER TABLE db_mail_user_state
  ADD KEY idx_mail_state_user_deleted (user_id, deleted_at, mail_id),
  DROP COLUMN updated_at;
