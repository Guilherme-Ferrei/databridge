CREATE TABLE customers (
  id BIGINT PRIMARY KEY,
  full_name VARCHAR(180) NOT NULL,
  email VARCHAR(220),
  active VARCHAR(12) NOT NULL,
  credit_limit NUMERIC(14,2),
  birth_date DATE,
  created_at TIMESTAMPTZ NOT NULL,
  metadata JSONB
);
CREATE TABLE orders (
  id BIGINT PRIMARY KEY,
  customer_id BIGINT NOT NULL REFERENCES customers(id),
  total NUMERIC(14,2) NOT NULL,
  status VARCHAR(30) NOT NULL,
  ordered_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_orders_customer ON orders(customer_id);
INSERT INTO customers VALUES
  (1,'  Ana Souza  ','ana@example.local','SIM',1500.00,'1988-04-12','2026-01-10T12:00:00Z','{"segment":"enterprise"}'),
  (2,'BRUNO LIMA','bruno@example.local','true',NULL,NULL,'2026-02-15T09:30:00Z','{"segment":"smb"}'),
  (3,'Carla Mendes',NULL,'0',999999999999.99,'1993-11-02','2026-03-20T18:45:00-03:00','{"segment":"trial"}');
INSERT INTO orders VALUES (101,1,249.90,'paid','2026-04-01T13:00:00Z'),(102,1,99.50,'pending','2026-04-02T15:20:00Z'),(103,2,1800.00,'paid','2026-04-03T11:10:00Z');

