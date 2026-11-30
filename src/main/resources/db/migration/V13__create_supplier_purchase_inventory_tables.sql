CREATE TYPE purchase_order_status AS ENUM ('DRAFT','SUBMITTED','APPROVED','RECEIVED','PARTIALLY_RECEIVED','CANCELLED');
CREATE TYPE inventory_transaction_type AS ENUM ('PURCHASE_RECEIPT','PRODUCTION_CONSUMPTION','WASTE','ADJUSTMENT_IN','ADJUSTMENT_OUT','TRANSFER_IN','TRANSFER_OUT');

CREATE TABLE suppliers (
 id BIGSERIAL PRIMARY KEY, supplier_code VARCHAR(30) NOT NULL UNIQUE, name VARCHAR(150) NOT NULL,
 contact_person VARCHAR(150), phone VARCHAR(20), email VARCHAR(255), address VARCHAR(255),
 status general_status NOT NULL DEFAULT 'ACTIVE', created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE UNIQUE INDEX uq_suppliers_code_ci ON suppliers(LOWER(supplier_code));

CREATE TABLE purchase_orders (
 id BIGSERIAL PRIMARY KEY, purchase_code VARCHAR(50) NOT NULL UNIQUE, store_id BIGINT NOT NULL REFERENCES stores(id),
 supplier_id BIGINT NOT NULL REFERENCES suppliers(id), employee_id BIGINT NOT NULL REFERENCES employees(id),
 status purchase_order_status NOT NULL DEFAULT 'DRAFT', total_amount DECIMAL(12,2) NOT NULL DEFAULT 0, note TEXT,
 ordered_at TIMESTAMP, received_at TIMESTAMP, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_purchase_orders_store ON purchase_orders(store_id);
CREATE INDEX idx_purchase_orders_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_purchase_orders_employee ON purchase_orders(employee_id);
CREATE INDEX idx_purchase_orders_status ON purchase_orders(status);

CREATE TABLE purchase_order_items (
 id BIGSERIAL PRIMARY KEY, purchase_order_id BIGINT NOT NULL REFERENCES purchase_orders(id), ingredient_id BIGINT NOT NULL REFERENCES ingredients(id),
 ordered_quantity DECIMAL(12,3) NOT NULL, received_quantity DECIMAL(12,3) NOT NULL DEFAULT 0, unit_cost DECIMAL(12,2) NOT NULL,
 subtotal DECIMAL(12,2) NOT NULL, CONSTRAINT uq_po_item UNIQUE(purchase_order_id,ingredient_id),
 CONSTRAINT ck_po_ordered CHECK(ordered_quantity>0), CONSTRAINT ck_po_received CHECK(received_quantity>=0), CONSTRAINT ck_po_cost CHECK(unit_cost>=0)
);
CREATE INDEX idx_po_items_ingredient ON purchase_order_items(ingredient_id);
CREATE TABLE inventory_batches (
 id BIGSERIAL PRIMARY KEY, store_id BIGINT NOT NULL REFERENCES stores(id), ingredient_id BIGINT NOT NULL REFERENCES ingredients(id),
 purchase_order_item_id BIGINT REFERENCES purchase_order_items(id), batch_code VARCHAR(50) NOT NULL, received_quantity DECIMAL(12,3) NOT NULL,
 remaining_quantity DECIMAL(12,3) NOT NULL, unit_cost DECIMAL(12,2) NOT NULL, received_at TIMESTAMP NOT NULL, expiry_date DATE,
 created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, CONSTRAINT uq_inventory_batch UNIQUE(store_id,ingredient_id,batch_code),
 CONSTRAINT ck_batch_received CHECK(received_quantity>0), CONSTRAINT ck_batch_remaining CHECK(remaining_quantity>=0)
);
CREATE INDEX idx_inventory_batches_store_ingredient ON inventory_batches(store_id,ingredient_id);
CREATE INDEX idx_inventory_batches_expiry ON inventory_batches(expiry_date);
CREATE TABLE inventory_transactions (
 id BIGSERIAL PRIMARY KEY, store_id BIGINT NOT NULL REFERENCES stores(id), employee_id BIGINT NOT NULL REFERENCES employees(id),
 purchase_order_id BIGINT REFERENCES purchase_orders(id), transaction_code VARCHAR(50) NOT NULL UNIQUE,
 transaction_type inventory_transaction_type NOT NULL, reference_code VARCHAR(50), note TEXT, created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_inventory_tx_store_created ON inventory_transactions(store_id,created_at);
CREATE TABLE inventory_transaction_items (
 id BIGSERIAL PRIMARY KEY, transaction_id BIGINT NOT NULL REFERENCES inventory_transactions(id), batch_id BIGINT NOT NULL REFERENCES inventory_batches(id),
 quantity DECIMAL(12,3) NOT NULL, unit_cost DECIMAL(12,2), note VARCHAR(255), CONSTRAINT ck_inventory_tx_qty CHECK(quantity>0)
);
CREATE INDEX idx_inventory_tx_items_batch ON inventory_transaction_items(batch_id);

