-- Catégories globales (idempotent via WHERE NOT EXISTS)
INSERT INTO ticket_category (name)
SELECT 'VIP' WHERE NOT EXISTS (SELECT 1 FROM ticket_category WHERE name = 'VIP');

INSERT INTO ticket_category (name)
SELECT 'Standard' WHERE NOT EXISTS (SELECT 1 FROM ticket_category WHERE name = 'Standard');

-- Organisateur
INSERT INTO users (name, email, password)
VALUES ('Organisateur Test', 'orga@test.com',
        '$2a$10$.4n5.Lo6mN2SJu8iIVMjlOkm63cc8Xwqqf7m1xVuD4iTSUgvh/rW6')
    ON CONFLICT (email) DO UPDATE SET password = EXCLUDED.password;

INSERT INTO organizer (id, organisation_name)
SELECT id, 'EventPro Corp' FROM users WHERE email = 'orga@test.com'
    ON CONFLICT (id) DO NOTHING;

-- Client
INSERT INTO users (name, email, password)
VALUES ('Client Test', 'client@test.com',
        '$2a$10$.4n5.Lo6mN2SJu8iIVMjlOkm63cc8Xwqqf7m1xVuD4iTSUgvh/rW6')
    ON CONFLICT (email) DO UPDATE SET password = EXCLUDED.password;

INSERT INTO client (id, phone)
SELECT id, '0600000000' FROM users WHERE email = 'client@test.com'
    ON CONFLICT (id) DO NOTHING;