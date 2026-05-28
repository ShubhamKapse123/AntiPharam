CREATE TABLE dead_letter_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    topic VARCHAR(100),
    payload JSON,
    error_message TEXT,
    created_at DATETIME
);
