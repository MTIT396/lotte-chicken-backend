CREATE TABLE employees (
    id             BIGSERIAL        PRIMARY KEY,
    store_id       BIGINT           NOT NULL,
    employee_code  VARCHAR(30)      NOT NULL,
    full_name      VARCHAR(150)     NOT NULL,
    email          VARCHAR(255)     NOT NULL,
    password  VARCHAR(255)     NOT NULL,
    phone          VARCHAR(20),
    status         employee_status  NOT NULL DEFAULT 'ACTIVE',
    created_at     TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP        NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_employees_employee_code UNIQUE (employee_code),
    CONSTRAINT uq_employees_email         UNIQUE (email),
    CONSTRAINT fk_employees_store
        FOREIGN KEY (store_id) REFERENCES stores (id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Indexes
CREATE INDEX idx_employees_store_id ON employees (store_id);

-- Comments
COMMENT ON TABLE  employees              IS 'Employee accounts';
COMMENT ON COLUMN employees.password IS 'BCrypt/Argon2 encoded password';
COMMENT ON COLUMN employees.status        IS 'ACTIVE | INACTIVE | SUSPENDED';