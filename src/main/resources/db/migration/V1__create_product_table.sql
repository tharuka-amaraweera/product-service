-- Step 5: Flyway V1 migration - Create product table with constraints and indexes
-- This schema matches the Product JPA entity created in Step 4
-- Note: Using TIMESTAMP instead of TIMESTAMPTZ for H2 test compatibility (will revisit in Step 16 with Testcontainers)

CREATE TABLE product (
    id UUID PRIMARY KEY,
    sku VARCHAR(64) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price NUMERIC(10,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT NOT NULL DEFAULT 0, -- optimistic locking version column (added after local reset)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP
);

-- Named unique constraint for SKU (matches JPA @UniqueConstraint)
ALTER TABLE product ADD CONSTRAINT uq_product_sku UNIQUE (sku);

-- Performance index for name-based searches (referenced in phase1.md section 7)
CREATE INDEX idx_product_name ON product (LOWER(name));

-- Comments for documentation
COMMENT ON TABLE product IS 'E-commerce product catalog with audit timestamps';
COMMENT ON COLUMN product.sku IS 'Stock Keeping Unit - unique product identifier';
COMMENT ON COLUMN product.status IS 'Product status: ACTIVE or INACTIVE';
COMMENT ON COLUMN product.version IS 'Version number for optimistic locking';
COMMENT ON COLUMN product.created_at IS 'UTC timestamp when product was created';
COMMENT ON COLUMN product.updated_at IS 'UTC timestamp when product was last modified';
