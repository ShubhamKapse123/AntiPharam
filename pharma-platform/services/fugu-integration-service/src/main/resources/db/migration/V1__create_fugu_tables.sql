CREATE TABLE fugu_sync_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    direction VARCHAR(50),
    fugu_ref_id VARCHAR(100),
    event_type VARCHAR(100),
    payload JSON,
    status VARCHAR(50),
    retries INT DEFAULT 0,
    created_at DATETIME
);
