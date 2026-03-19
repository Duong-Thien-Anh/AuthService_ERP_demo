-- Initialize default roles
INSERT INTO roles (name, description) VALUES ('ROLE_ADMIN', 'Administrator role');
INSERT INTO roles (name, description) VALUES ('ROLE_USER', 'Standard user role');
INSERT INTO roles (name, description) VALUES ('ROLE_MODERATOR', 'Moderator role');

-- Create initial admin user (password: admin123)
INSERT INTO users_auth (username, email, password, first_name, last_name, enabled,
                        is_account_non_expired, is_account_non_locked, is_credentials_non_expired)
VALUES ('admin', 'admin@erp.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36P4/R1i',
        'Admin', 'User', true, true, true, true);

-- Assign admin role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT (SELECT id FROM users_auth WHERE username = 'admin'), (SELECT id FROM roles WHERE name = 'ROLE_ADMIN');

