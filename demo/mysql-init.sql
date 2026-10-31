CREATE TABLE products (
  id BIGINT PRIMARY KEY,
  sku VARCHAR(40) NOT NULL UNIQUE,
  name VARCHAR(180) NOT NULL,
  price DECIMAL(12,2),
  available TINYINT(1),
  updated_at DATETIME
);
CREATE TABLE inventory (
  id BIGINT PRIMARY KEY,
  product_id BIGINT NOT NULL,
  warehouse VARCHAR(40) NOT NULL,
  quantity INT NOT NULL,
  CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES products(id)
);
INSERT INTO products VALUES (1,'DB-001','Notebook Stand',129.90,1,'2026-05-01 10:00:00'),(2,'DB-002','USB-C Hub',299.00,1,'2026-05-02 10:00:00'),(3,'DB-003','Legacy Adapter',NULL,0,'2026-05-03 10:00:00');
INSERT INTO inventory VALUES (1,1,'SP-01',18),(2,2,'SP-01',7),(3,3,'RJ-02',0);

