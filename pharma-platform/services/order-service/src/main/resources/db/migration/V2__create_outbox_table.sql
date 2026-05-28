CREATE TABLE outbox_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    aggregate_id VARCHAR(36),
    aggregate_type VARCHAR(100),
    event_type VARCHAR(100),
    payload JSON,
    published BOOLEAN DEFAULT FALSE,
    created_at DATETIME,
    published_at DATETIME
);

CREATE INDEX idx_outbox_published ON outbox_events(published, created_at);
