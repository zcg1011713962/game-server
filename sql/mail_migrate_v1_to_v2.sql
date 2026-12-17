-- Prerequisite: back up db_mail and db_mail_user_state, stop mail writes,
-- and confirm this is the previous two-table schema. Do not run twice.
SELECT COUNT(*) AS state_rows_before,
       SUM(read_at IS NOT NULL) AS read_rows_before,
       SUM(claimed_at IS NOT NULL) AS claimed_rows_before,
       SUM(deleted_at IS NOT NULL) AS deleted_rows_before
FROM db_mail_user_state;

ALTER TABLE db_mail_user_state
  ADD COLUMN updated_at DATETIME(3) NULL COMMENT '状态最后修改时间' AFTER created_at;

-- Existing rows have no true historical update timestamp. Use the latest known
-- state transition; for untouched rows fall back to created_at.
UPDATE db_mail_user_state
SET updated_at = GREATEST(
  created_at,
  COALESCE(read_at, created_at),
  COALESCE(claimed_at, created_at),
  COALESCE(deleted_at, created_at)
);

ALTER TABLE db_mail_user_state
  MODIFY COLUMN updated_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3)
    ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '状态最后修改时间',
  DROP INDEX idx_mail_state_user_deleted;

SELECT COUNT(*) AS state_rows_after,
       SUM(read_at IS NOT NULL) AS read_rows_after,
       SUM(claimed_at IS NOT NULL) AS claimed_rows_after,
       SUM(deleted_at IS NOT NULL) AS deleted_rows_after,
       SUM(updated_at IS NULL) AS missing_updated_at
FROM db_mail_user_state;

SELECT user_id, mail_id, created_at, updated_at, read_at, claimed_at, deleted_at
FROM db_mail_user_state ORDER BY id DESC LIMIT 20;
