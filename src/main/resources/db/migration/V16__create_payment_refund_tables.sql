CREATE TYPE payment_status AS ENUM ('PENDING','SUCCESS','FAILED','CANCELLED');
CREATE TYPE refund_status AS ENUM ('PENDING','SUCCESS','FAILED','CANCELLED');

CREATE TABLE payment_methods (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    status general_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_payment_method_code CHECK (code ~ '^[A-Z][A-Z0-9_]{0,29}$')
);
INSERT INTO payment_methods(code, name) VALUES ('CASH', 'Tiền mặt');

CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    payment_method_id BIGINT NOT NULL REFERENCES payment_methods(id),
    payment_code VARCHAR(50) NOT NULL UNIQUE,
    amount DECIMAL(12,2) NOT NULL CHECK (amount >= 0),
    cash_received DECIMAL(12,2) NOT NULL CHECK (cash_received >= amount),
    status payment_status NOT NULL DEFAULT 'PENDING',
    transaction_reference VARCHAR(150),
    idempotency_key VARCHAR(100) NOT NULL,
    processed_by BIGINT NOT NULL REFERENCES employees(id),
    processing_note TEXT,
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_payment_request UNIQUE(order_id, idempotency_key),
    CONSTRAINT ck_payment_paid_at CHECK ((status = 'SUCCESS') = (paid_at IS NOT NULL))
);
CREATE INDEX idx_payments_order_status ON payments(order_id, status);
CREATE INDEX idx_payments_method ON payments(payment_method_id);
CREATE INDEX idx_payments_reference ON payments(transaction_reference);
CREATE INDEX idx_payments_employee ON payments(processed_by);
-- One pending/successful collection per order; failed/cancelled attempts remain auditable.
CREATE UNIQUE INDEX uq_order_open_or_success_payment ON payments(order_id) WHERE status IN ('PENDING','SUCCESS');

CREATE TABLE refunds (
    id BIGSERIAL PRIMARY KEY,
    payment_id BIGINT NOT NULL REFERENCES payments(id),
    refund_code VARCHAR(50) NOT NULL UNIQUE,
    amount DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    reason TEXT NOT NULL CHECK (length(trim(reason)) > 0),
    status refund_status NOT NULL DEFAULT 'PENDING',
    processed_by BIGINT NOT NULL REFERENCES employees(id),
    idempotency_key VARCHAR(100) NOT NULL,
    processing_note TEXT,
    refunded_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_refund_request UNIQUE(payment_id, idempotency_key),
    CONSTRAINT ck_refund_processed_at CHECK ((status = 'SUCCESS') = (refunded_at IS NOT NULL))
);
CREATE INDEX idx_refunds_payment ON refunds(payment_id);
CREATE INDEX idx_refunds_employee ON refunds(processed_by);
CREATE INDEX idx_refunds_status ON refunds(status);

ALTER TABLE orders ADD COLUMN refunded_amount DECIMAL(12,2) NOT NULL DEFAULT 0
    CHECK (refunded_amount >= 0 AND refunded_amount <= paid_amount);
ALTER TABLE orders DROP CONSTRAINT ck_order_payment;
ALTER TABLE orders ADD CONSTRAINT ck_order_payment CHECK (
    (status IN ('DRAFT','PENDING_PAYMENT','CANCELLED') AND paid_amount = 0
        AND cash_received = 0 AND paid_at IS NULL AND refunded_amount = 0)
    OR (status IN ('PAID','PREPARING','COMPLETED') AND paid_amount = total_amount AND paid_at IS NOT NULL
        AND (status = 'COMPLETED' OR refunded_amount = 0))
    OR (status = 'CANCELLED' AND paid_amount > 0 AND paid_amount = total_amount
        AND refunded_amount = paid_amount AND paid_at IS NOT NULL)
);

-- Reconcile cash collections made through /orders/{id}/pay before this module existed.
INSERT INTO payments(order_id, payment_method_id, payment_code, amount, cash_received, status,
                     transaction_reference, idempotency_key, processed_by, paid_at, created_at)
SELECT o.id, m.id, 'LEGACY-' || o.id, o.paid_amount, o.cash_received, 'SUCCESS',
       o.order_code, 'LEGACY-CASH-' || o.id, o.employee_id, o.paid_at, o.paid_at
FROM orders o CROSS JOIN payment_methods m WHERE o.paid_at IS NOT NULL AND m.code = 'CASH';

INSERT INTO permissions(permission_code, name, module) VALUES
    ('PAYMENT_METHOD_VIEW','Xem phương thức thanh toán','PAYMENT'),
    ('PAYMENT_METHOD_MANAGE','Quản lý phương thức thanh toán','PAYMENT'),
    ('PAYMENT_VIEW','Xem thanh toán','PAYMENT'),
    ('PAYMENT_CREATE','Tạo yêu cầu thanh toán','PAYMENT'),
    ('PAYMENT_PROCESS','Xử lý thanh toán tiền mặt','PAYMENT'),
    ('REFUND_VIEW','Xem hoàn tiền','REFUND'),
    ('REFUND_CREATE','Tạo yêu cầu hoàn tiền','REFUND'),
    ('REFUND_PROCESS','Xử lý hoàn tiền mặt','REFUND')
ON CONFLICT (permission_code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.permission_code IN ('PAYMENT_METHOD_VIEW','PAYMENT_METHOD_MANAGE',
    'PAYMENT_VIEW','PAYMENT_CREATE','PAYMENT_PROCESS','REFUND_VIEW','REFUND_CREATE','REFUND_PROCESS')
ON CONFLICT (role_id, permission_id) DO NOTHING;
