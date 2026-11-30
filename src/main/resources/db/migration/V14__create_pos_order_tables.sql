CREATE TYPE order_status AS ENUM ('DRAFT','PENDING_PAYMENT','PAID','PREPARING','COMPLETED','CANCELLED');
CREATE TYPE preparation_status AS ENUM ('QUEUED','PREPARING','COMPLETED','CANCELLED');

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    order_code VARCHAR(50) NOT NULL UNIQUE,
    store_id BIGINT NOT NULL REFERENCES stores(id),
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    customer_id BIGINT,
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (subtotal >= 0),
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0 AND discount_amount <= subtotal),
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (total_amount = subtotal - discount_amount),
    paid_amount DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (paid_amount >= 0),
    cash_received DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (cash_received >= paid_amount),
    paid_at TIMESTAMP,
    status order_status NOT NULL DEFAULT 'DRAFT',
    note TEXT,
    cancellation_reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_order_payment CHECK (
        (status IN ('DRAFT','PENDING_PAYMENT','CANCELLED') AND paid_amount = 0 AND cash_received = 0 AND paid_at IS NULL)
        OR (status IN ('PAID','PREPARING','COMPLETED') AND paid_amount = total_amount AND paid_at IS NOT NULL))
);
CREATE INDEX idx_orders_store_created ON orders(store_id, created_at);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_employee ON orders(employee_id);
CREATE INDEX idx_orders_status ON orders(status);

CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    menu_item_id BIGINT NOT NULL REFERENCES menu_items(id),
    item_name VARCHAR(150) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL CHECK (unit_price >= 0),
    quantity INT NOT NULL CHECK (quantity BETWEEN 1 AND 9999),
    discount_amount DECIMAL(12,2) NOT NULL DEFAULT 0 CHECK (discount_amount >= 0 AND discount_amount <= unit_price * quantity),
    subtotal DECIMAL(12,2) NOT NULL CHECK (subtotal = unit_price * quantity - discount_amount),
    preparation_status preparation_status NOT NULL DEFAULT 'QUEUED'
);
CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_menu ON order_items(menu_item_id);

CREATE TABLE preparation_tasks (
    id BIGSERIAL PRIMARY KEY,
    order_item_id BIGINT NOT NULL UNIQUE REFERENCES order_items(id),
    recipe_id BIGINT NOT NULL REFERENCES recipes(id),
    employee_id BIGINT REFERENCES employees(id),
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity BETWEEN 1 AND 9999),
    status preparation_status NOT NULL DEFAULT 'QUEUED',
    started_at TIMESTAMP,
    completed_at TIMESTAMP,
    note TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_task_times CHECK (
        (status IN ('QUEUED','CANCELLED') AND started_at IS NULL AND completed_at IS NULL)
        OR (status = 'PREPARING' AND started_at IS NOT NULL AND completed_at IS NULL)
        OR (status = 'COMPLETED' AND started_at IS NOT NULL AND completed_at >= started_at))
);
CREATE INDEX idx_preparation_tasks_recipe ON preparation_tasks(recipe_id);
CREATE INDEX idx_preparation_tasks_employee ON preparation_tasks(employee_id);
CREATE INDEX idx_preparation_tasks_status ON preparation_tasks(status, created_at);

-- Preserve the recipe used at payment even when its source version is edited later.
CREATE TABLE preparation_task_ingredients (
    task_id BIGINT NOT NULL REFERENCES preparation_tasks(id),
    ingredient_id BIGINT NOT NULL REFERENCES ingredients(id),
    quantity_required DECIMAL(12,3) NOT NULL CHECK (quantity_required > 0),
    PRIMARY KEY(task_id, ingredient_id)
);
CREATE INDEX idx_task_ingredients_ingredient ON preparation_task_ingredients(ingredient_id);

INSERT INTO permissions(permission_code, name, module)
VALUES ('POS_MENU_VIEW','POS_MENU_VIEW','POS'),
       ('ORDER_VIEW','ORDER_VIEW','ORDER'), ('ORDER_CREATE','ORDER_CREATE','ORDER'),
       ('ORDER_UPDATE','ORDER_UPDATE','ORDER'), ('ORDER_CANCEL','ORDER_CANCEL','ORDER'),
       ('ORDER_PAY','ORDER_PAY','ORDER'), ('KITCHEN_VIEW','KITCHEN_VIEW','KITCHEN'),
       ('KITCHEN_UPDATE','KITCHEN_UPDATE','KITCHEN')
ON CONFLICT (permission_code) DO NOTHING;
INSERT INTO role_permissions(role_id, permission_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permissions p
WHERE r.name = 'ADMIN' AND p.permission_code IN (
    'POS_MENU_VIEW','ORDER_VIEW','ORDER_CREATE','ORDER_UPDATE','ORDER_CANCEL','ORDER_PAY','KITCHEN_VIEW','KITCHEN_UPDATE')
ON CONFLICT (role_id, permission_id) DO NOTHING;
