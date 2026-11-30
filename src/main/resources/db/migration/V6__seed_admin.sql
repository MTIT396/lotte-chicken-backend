INSERT INTO stores (id, store_code, name, address, phone, status)
VALUES (1, 'STORE-HQ', 'Head Office', '123 Main St', '0900000000', 'ACTIVE')
ON CONFLICT (id) DO NOTHING;

INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'System administrator'),
    ('STORE_MANAGER', 'Manage a store'),
    ('STAFF', 'Regular employee')
ON CONFLICT (name) DO NOTHING;

INSERT INTO employees (store_id, employee_code, full_name, email, password, status)
VALUES (
    (SELECT id FROM stores WHERE store_code = 'STORE-HQ'),
    'EMP-ADMIN-001', 'System Admin', 'admin@lotte.vn',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'ACTIVE'
)
ON CONFLICT (employee_code) DO NOTHING;

-- pass: admin123

INSERT INTO employee_roles (employee_id, role_id)
SELECT e.id, r.id
FROM employees e, roles r
WHERE e.employee_code = 'EMP-ADMIN-001'
  AND r.name = 'ADMIN'
ON CONFLICT DO NOTHING;