DROP SCHEMA IF EXISTS products_schema CASCADE;
CREATE SCHEMA products_schema;
SET search_path TO products_schema;

CREATE TABLE products (
                          id BIGSERIAL PRIMARY KEY,
                          code VARCHAR(32) NOT NULL UNIQUE,
                          name VARCHAR(255) NOT NULL,
                          price_eur NUMERIC(10, 2) NOT NULL CHECK (price_eur >= 0),
                          is_available BOOLEAN NOT NULL DEFAULT TRUE,
                          created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_products_code ON products (code);
CREATE INDEX idx_products_name ON products (name);
