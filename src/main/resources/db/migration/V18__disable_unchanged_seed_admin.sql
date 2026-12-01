-- Disable only the publicly seeded administrator credential.
-- Preserve administrators whose password has already been rotated.
UPDATE employees
SET status = 'INACTIVE', updated_at = CURRENT_TIMESTAMP
WHERE employee_code = 'EMP-ADMIN-001'
  AND password = '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy';