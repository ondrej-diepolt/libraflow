-- LibraFlow User Service – seed data pro development
--
-- BCrypt hashe vygenerované přes Spring Security BCryptPasswordEncoder
-- (cost factor 10) – odpovídají heslům:
--   admin123  → admin uživatel s rolí ROLE_ADMIN
--   member123 → member uživatel s rolí ROLE_MEMBER
--
-- POZNÁMKA: V produkčním prostředí by se seed admin uživatel vytvářel jinak –
-- typicky přes environment proměnné nebo dedicated bootstrap proces.
-- Pro semestrální projekt je tento přístup OK (jen dev/H2 in-memory DB).

INSERT INTO users (username, email, password, first_name, last_name, role)
VALUES
    ('admin', 'admin@libraflow.cz',
     '$2a$10$9CQbSU01g61VLeDuqnp3b.Z85N2NHte3M0nYrbj8np.dkUXBHQUSa',
     'System', 'Administrator', 'ROLE_ADMIN'),
    ('member', 'member@libraflow.cz',
     '$2a$10$WsJQMN1zFTd9yU16ZLXQ.Oh/Ow5fjCaW1pVyNkl5swBckLy0yQQk2',
     'Test', 'Member', 'ROLE_MEMBER');