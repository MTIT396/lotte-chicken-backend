CREATE TABLE units (
    id BIGSERIAL PRIMARY KEY,
    unit_code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    unit_type VARCHAR(30) NOT NULL,
    CONSTRAINT ck_units_type CHECK(unit_type IN ('WEIGHT', 'VOLUME', 'COUNT'))
);
CREATE TABLE ingredients (
    id BIGSERIAL PRIMARY KEY,
    ingredient_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    base_unit_id BIGINT NOT NULL REFERENCES units(id),
    minimum_stock DECIMAL(12,3) NOT NULL DEFAULT 0,
    status general_status NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_ingredients_stock CHECK(minimum_stock >= 0)
);
CREATE INDEX idx_ingredients_name ON ingredients(name);
CREATE INDEX idx_ingredients_unit ON ingredients(base_unit_id);

CREATE TABLE recipes (
    id BIGSERIAL PRIMARY KEY,
    menu_item_id BIGINT NOT NULL REFERENCES menu_items(id),
    version INT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    effective_from TIMESTAMP,
    effective_to TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_recipes_item_version UNIQUE(menu_item_id, version),
    CONSTRAINT ck_recipes_version CHECK(version > 0),
    CONSTRAINT ck_recipes_status CHECK(status IN ('DRAFT', 'ACTIVE', 'INACTIVE')),
    CONSTRAINT ck_recipes_effective CHECK(effective_to IS NULL OR effective_from IS NULL OR effective_to > effective_from)
);
CREATE INDEX idx_recipes_item ON recipes(menu_item_id);

CREATE TABLE recipe_items (
    recipe_id BIGINT NOT NULL REFERENCES recipes(id),
    ingredient_id BIGINT NOT NULL REFERENCES ingredients(id),
    quantity_required DECIMAL(12,3) NOT NULL,
    note VARCHAR(255),
    PRIMARY KEY(recipe_id, ingredient_id),
    CONSTRAINT ck_recipe_items_quantity CHECK(quantity_required > 0)
);
CREATE INDEX idx_recipe_items_ingredient ON recipe_items(ingredient_id);

