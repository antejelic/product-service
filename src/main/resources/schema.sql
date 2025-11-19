DROP SCHEMA IF EXISTS products CASCADE;
CREATE SCHEMA products;
SET search_path TO products;

CREATE TABLE products (
      id BIGSERIAL PRIMARY KEY,
      code VARCHAR(10) NOT NULL UNIQUE CHECK (char_length(code) = 10),
      name VARCHAR(255) NOT NULL,
      price_eur NUMERIC(10, 2) NOT NULL CHECK (price_eur >= 0),
      is_available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_products_code ON products (code);
CREATE INDEX idx_products_name ON products (name);
