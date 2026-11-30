CREATE TABLE stores (
    id          BIGSERIAL       PRIMARY KEY,
    store_code  VARCHAR(30)     NOT NULL,
    name        VARCHAR(150)    NOT NULL,
    address     VARCHAR(255)    NOT NULL,
    phone       VARCHAR(20),
    status      general_status  NOT NULL DEFAULT 'ACTIVE',
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_stores_store_code UNIQUE (store_code)
);

-- Comments
COMMENT ON TABLE  stores             IS 'Store / branch information';
COMMENT ON COLUMN stores.store_code  IS 'Unique store code';
COMMENT ON COLUMN stores.status      IS 'Store status: ACTIVE | INACTIVE';