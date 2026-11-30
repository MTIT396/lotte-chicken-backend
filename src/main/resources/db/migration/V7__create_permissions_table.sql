CREATE TABLE permissions (
    id               BIGSERIAL     PRIMARY KEY,
    permission_code  VARCHAR(100)  NOT NULL,
    name             VARCHAR(150)  NOT NULL,
    module           VARCHAR(50)   NOT NULL,
    description      VARCHAR(255),
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_permissions_permission_code UNIQUE (permission_code)
);

CREATE INDEX idx_permissions_module ON permissions (module);

COMMENT ON TABLE  permissions                  IS 'Authorization permissions';
COMMENT ON COLUMN permissions.permission_code  IS 'Unique permission code (e.g. EMPLOYEE_CREATE)';
COMMENT ON COLUMN permissions.module           IS 'Module grouping (e.g. EMPLOYEE, ORDER, MENU)';