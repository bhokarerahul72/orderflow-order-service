CREATE TABLE orders (
  id UUID PRIMARY KEY,
  customer_id VARCHAR(100) NOT NULL,
  status VARCHAR(32) NOT NULL,
  rejection_code VARCHAR(80),
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL,
  version BIGINT NOT NULL DEFAULT 0
);
CREATE TABLE order_items (
  id UUID PRIMARY KEY,
  order_id UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
  product_id VARCHAR(100) NOT NULL,
  quantity INTEGER NOT NULL CHECK (quantity > 0)
);
CREATE TABLE processed_events (event_id UUID PRIMARY KEY, processed_at TIMESTAMPTZ NOT NULL);
CREATE TABLE idempotency_records (
  key VARCHAR(200) PRIMARY KEY,
  request_hash CHAR(64) NOT NULL,
  order_id UUID NOT NULL REFERENCES orders(id)
);
CREATE TABLE outbox_events (
  event_id UUID PRIMARY KEY,
  topic VARCHAR(120) NOT NULL,
  aggregate_id VARCHAR(100) NOT NULL,
  event_type VARCHAR(100) NOT NULL,
  correlation_id VARCHAR(100) NOT NULL,
  payload TEXT NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL,
  published_at TIMESTAMPTZ,
  attempts INTEGER NOT NULL DEFAULT 0
);
CREATE INDEX ix_outbox_unpublished ON outbox_events(occurred_at) WHERE published_at IS NULL;
