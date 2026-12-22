INSERT INTO roles (code, name, description)
VALUES
    ('REQUESTER', 'Requester', 'End user who creates and tracks support tickets'),
    ('AGENT', 'Support Agent', 'Support team member assigned to resolve tickets'),
    ('SUPERVISOR', 'Team Supervisor', 'Support team lead who assigns and oversees team tickets'),
    ('ADMIN', 'System Administrator', 'Manages users, roles, support teams, and master data')
ON CONFLICT (code) DO NOTHING;

INSERT INTO users (username, employee_number, full_name, email, phone, password_hash, is_active)
VALUES (
    'admin',
    'EMP-0001',
    'System Administrator',
    'admin@kodadesk.local',
    '081200000001',
    '$argon2i$v=19$m=16,t=2,p=1$c0hCaHZGYkJEb3RCSzJTeQ$GVsmKl9rTNkHCwTGyaHMFw',
    TRUE
)
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u
CROSS JOIN roles r
WHERE u.username = 'admin'
  AND r.code = 'ADMIN'
ON CONFLICT (user_id, role_id) DO NOTHING;
