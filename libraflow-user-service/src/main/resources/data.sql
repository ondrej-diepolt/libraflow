-- LibraFlow User Service – seed data pro development
--
-- BCrypt hashe vygenerované z hesel:
--   admin123  → $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
--   member123 → $2a$10$5sWmL9VPYZ0YDw1QV/RHmO2hHEzCYUf9bJZ2oBfDXNyB6lNxXFqRO
--
-- Tyto hashe jsou kompatibilní se Spring Security BCryptPasswordEncoder
-- (cost factor 10, který je default).
--
-- POZNÁMKA: V produkčním prostředí by se seed admin uživatel vytvářel jinak –
-- typicky přes environment proměnné nebo dedicated bootstrap proces.
-- Pro semestrální projekt je tento přístup OK (jen dev/H2 in-memory DB).

INSERT INTO users (username, email, password, first_name, last_name, role)
VALUES
    ('admin', 'admin@libraflow.cz',
     '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
     'System', 'Administrator', 'ROLE_ADMIN'),
    ('member', 'member@libraflow.cz',
     '$2a$10$5sWmL9VPYZ0YDw1QV/RHmO2hHEzCYUf9bJZ2oBfDXNyB6lNxXFqRO',
     'Test', 'Member', 'ROLE_MEMBER');