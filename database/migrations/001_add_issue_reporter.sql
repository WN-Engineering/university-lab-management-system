BEGIN;

ALTER TABLE maintenance_issue
ADD COLUMN reported_by_user_id INTEGER;

ALTER TABLE maintenance_issue
ADD CONSTRAINT fk_issue_reporter
FOREIGN KEY (reported_by_user_id)
REFERENCES app_user(user_id)
ON DELETE RESTRICT;

CREATE INDEX idx_maintenance_issue_reporter
ON maintenance_issue(reported_by_user_id);

COMMIT;