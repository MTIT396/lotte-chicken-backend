--ALTER TABLE stores ADD COLUMN deleted_at TIMESTAMP;
--ALTER TABLE employees ADD COLUMN deleted_at TIMESTAMP;
--ALTER TABLE roles ADD COLUMN deleted_at TIMESTAMP;
ALTER TABLE roles ADD COLUMN status general_status NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE permissions ADD COLUMN deleted_at TIMESTAMP;
ALTER TABLE permissions ADD COLUMN updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE permissions ADD COLUMN status general_status NOT NULL DEFAULT 'ACTIVE';
-- Match the case-insensitive uniqueness enforced by the API. Existing case-only duplicates must be resolved before migrating.
CREATE UNIQUE INDEX uq_roles_name_ci ON roles (LOWER(name));
CREATE UNIQUE INDEX uq_permissions_code_ci ON permissions (LOWER(permission_code));
CREATE UNIQUE INDEX uq_stores_code_ci ON stores (LOWER(store_code));
CREATE UNIQUE INDEX uq_employees_code_ci ON employees (LOWER(employee_code));
CREATE UNIQUE INDEX uq_employees_email_ci ON employees (LOWER(email));
