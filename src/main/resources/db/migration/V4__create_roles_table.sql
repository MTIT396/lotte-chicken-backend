CREATE TABLE roles (
    id           BIGSERIAL     PRIMARY KEY,
    name         VARCHAR(50)   NOT NULL,
    description  VARCHAR(255),
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,


    CONSTRAINT uq_roles_name UNIQUE (name)
);

COMMENT ON TABLE  roles       IS 'Authorization roles';
COMMENT ON COLUMN roles.name  IS 'Unique role name (e.g. ADMIN, MANAGER, STAFF)';