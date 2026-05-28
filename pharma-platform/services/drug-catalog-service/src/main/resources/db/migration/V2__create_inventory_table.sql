CREATE TABLE inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drug_id BIGINT UNIQUE NOT NULL,
    quantity INT NOT NULL,
    reserved_qty INT DEFAULT 0,
    expiry_date DATE,
    version BIGINT DEFAULT 0,
    updated_at DATETIME,
    CONSTRAINT fk_inventory_drug FOREIGN KEY (drug_id) REFERENCES drugs(id)
);
