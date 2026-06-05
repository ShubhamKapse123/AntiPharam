CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(36),
    type VARCHAR(30) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT,
    recipient VARCHAR(100),
    channel VARCHAR(20) DEFAULT 'IN_APP',
    sent BOOLEAN DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notifications_order_id (order_id),
    INDEX idx_notifications_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
