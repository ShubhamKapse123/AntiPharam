CREATE TABLE manufacturers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    license_no VARCHAR(100) UNIQUE NOT NULL,
    country VARCHAR(100),
    status VARCHAR(50)
);

CREATE TABLE drugs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    drug_code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(200) NOT NULL,
    manufacturer_id BIGINT,
    category VARCHAR(100),
    status VARCHAR(50),
    version BIGINT DEFAULT 0,
    created_at DATETIME,
    updated_at DATETIME,
    CONSTRAINT fk_manufacturer FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(id)
);

-- Note: MySQL requires FULLTEXT index on InnoDB (supported in 5.6+)
CREATE FULLTEXT INDEX idx_drugs_name ON drugs(name);
