BEGIN;

CREATE UNIQUE INDEX uq_single_admin
ON app_user (role)
WHERE role = 'ADMIN';

COMMIT;