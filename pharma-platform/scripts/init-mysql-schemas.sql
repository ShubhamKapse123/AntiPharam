#!/bin/bash

# This script is mapped to /docker-entrypoint-initdb.d/ in the MySQL container
# and runs automatically on first start.

CREATE DATABASE IF NOT EXISTS catalog_db;
CREATE DATABASE IF NOT EXISTS order_db;
CREATE DATABASE IF NOT EXISTS fugu_db;

GRANT ALL PRIVILEGES ON catalog_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON order_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON fugu_db.* TO 'root'@'%';
FLUSH PRIVILEGES;
