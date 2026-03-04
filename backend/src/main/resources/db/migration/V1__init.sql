CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS pricing_record (
  id UUID PRIMARY KEY,
  store_id VARCHAR(64) NOT NULL,
  sku VARCHAR(64) NOT NULL,
  product_name VARCHAR(255) NOT NULL,
  price NUMERIC(12,2) NOT NULL,
  price_date DATE NOT NULL,
  source_file VARCHAR(512),
  row_version BIGINT NOT NULL DEFAULT 0,
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_store_sku_date
  ON pricing_record (store_id, sku, price_date);

CREATE INDEX IF NOT EXISTS idx_store_date ON pricing_record (store_id, price_date);
CREATE INDEX IF NOT EXISTS idx_sku_date ON pricing_record (sku, price_date);
