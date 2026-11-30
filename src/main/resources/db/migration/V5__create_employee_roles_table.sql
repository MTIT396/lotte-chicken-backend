CREATE TABLE employee_roles (
    employee_id  BIGINT  NOT NULL,
    role_id      BIGINT  NOT NULL,

    CONSTRAINT pk_employee_roles PRIMARY KEY (employee_id, role_id),
    CONSTRAINT fk_employee_roles_employee
        FOREIGN KEY (employee_id) REFERENCES employees (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_employee_roles_role
        FOREIGN KEY (role_id) REFERENCES roles (id)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE INDEX idx_employee_roles_role_id ON employee_roles (role_id);

COMMENT ON TABLE employee_roles IS 'Many-to-many mapping between employees and roles';