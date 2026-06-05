-- Pre-seeded admin user for demo purposes
-- Password: admin123 (BCrypt encoded with strength 12)
-- Generated using: new BCryptPasswordEncoder(12).encode("admin123")
INSERT INTO users (username, email, password, role, active)
VALUES ('admin', 'admin@pharma.com', '$2a$12$LJ3m4ys3LHDaq3MnUBGaseqdLYhFmPuxlSdFJHCp.o1L6IgnYSVCa', 'ADMIN', TRUE)
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO users (username, email, password, role, active)
VALUES ('pharmacist', 'pharmacist@pharma.com', '$2a$12$LJ3m4ys3LHDaq3MnUBGaseqdLYhFmPuxlSdFJHCp.o1L6IgnYSVCa', 'PHARMACIST', TRUE)
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO users (username, email, password, role, active)
VALUES ('operator', 'operator@pharma.com', '$2a$12$LJ3m4ys3LHDaq3MnUBGaseqdLYhFmPuxlSdFJHCp.o1L6IgnYSVCa', 'OPERATOR', TRUE)
ON DUPLICATE KEY UPDATE username = username;
