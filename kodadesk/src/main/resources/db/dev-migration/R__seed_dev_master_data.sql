INSERT INTO users (username, employee_number, full_name, email, phone, password_hash, is_active)
VALUES
    ('spv.it', 'EMP-1001', 'Budi Santoso', 'budi.spv@kodadesk.local', '081211110001', '$argon2i$v=19$m=16,t=2,p=1$V0hDZ1ExT052WXl1aFY4Ug$qOzwyrtaZVIEfC6r0pK8LQ', TRUE),
    ('agent.andi', 'EMP-1002', 'Andi Pratama', 'andi.agent@kodadesk.local', '081211110002', '$argon2i$v=19$m=16,t=2,p=1$V0hDZ1ExT052WXl1aFY4Ug$qOzwyrtaZVIEfC6r0pK8LQ', TRUE),
    ('agent.siti', 'EMP-1003', 'Siti Rahma', 'siti.agent@kodadesk.local', '081211110003', '$argon2i$v=19$m=16,t=2,p=1$V0hDZ1ExT052WXl1aFY4Ug$qOzwyrtaZVIEfC6r0pK8LQ', TRUE),
    ('spv.infra', 'EMP-1004', 'Dimas Saputra', 'dimas.spv@kodadesk.local', '081211110004', '$argon2i$v=19$m=16,t=2,p=1$V0hDZ1ExT052WXl1aFY4Ug$qOzwyrtaZVIEfC6r0pK8LQ', TRUE),
    ('req.rina', 'EMP-2001', 'Rina Wijaya', 'rina.req@kodadesk.local', '081222220001', '$argon2i$v=19$m=16,t=2,p=1$V0hDZ1ExT052WXl1aFY4Ug$qOzwyrtaZVIEfC6r0pK8LQ', TRUE),
    ('req.eko', 'EMP-2002', 'Eko Nugroho', 'eko.req@kodadesk.local', '081222220002', '$argon2i$v=19$m=16,t=2,p=1$V0hDZ1ExT052WXl1aFY4Ug$qOzwyrtaZVIEfC6r0pK8LQ', TRUE)
ON CONFLICT (username) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'SUPERVISOR' WHERE u.username IN ('spv.it', 'spv.infra')
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'AGENT' WHERE u.username IN ('agent.andi', 'agent.siti')
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id FROM users u JOIN roles r ON r.code = 'REQUESTER' WHERE u.username IN ('req.rina', 'req.eko')
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO support_teams (code, name, description, is_active)
VALUES
    ('IT-SUP', 'IT Support & Helpdesk', 'Handles hardware, laptop, printer, and desktop software issues', TRUE),
    ('NET-INFRA', 'Network & Infrastructure', 'Handles VPN, Wi-Fi, server access, and email infrastructure', TRUE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'SUPERVISOR', TRUE
FROM support_teams st JOIN users u ON u.username = 'spv.it'
WHERE st.code = 'IT-SUP'
ON CONFLICT (support_team_id, user_id) DO NOTHING;

INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'AGENT', TRUE
FROM support_teams st JOIN users u ON u.username IN ('agent.andi', 'agent.siti')
WHERE st.code = 'IT-SUP'
ON CONFLICT (support_team_id, user_id) DO NOTHING;

INSERT INTO support_team_members (support_team_id, user_id, member_role, is_active)
SELECT st.id, u.id, 'SUPERVISOR', TRUE
FROM support_teams st JOIN users u ON u.username = 'spv.infra'
WHERE st.code = 'NET-INFRA'
ON CONFLICT (support_team_id, user_id) DO NOTHING;

INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'HARDWARE', 'Hardware & Peripherals', 'Laptop, monitor, keyboard, mouse, and printer issues', TRUE
FROM support_teams st WHERE st.code = 'IT-SUP'
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'SOFTWARE', 'Desktop Software & OS', 'Operating system, office suite, and internal app installation', TRUE
FROM support_teams st WHERE st.code = 'IT-SUP'
ON CONFLICT (code) DO NOTHING;

INSERT INTO categories (support_team_id, code, name, description, is_active)
SELECT st.id, 'NETWORK', 'Network & VPN', 'Internet connectivity, office Wi-Fi, and remote VPN access', TRUE
FROM support_teams st WHERE st.code = 'NET-INFRA'
ON CONFLICT (code) DO NOTHING;

INSERT INTO tickets (
    ticket_number, requester_id, category_id, support_team_id, assignee_id,
    title, description, ticket_type, priority, status, version
)
SELECT
    'TKT-202612-0001',
    req.id,
    cat.id,
    cat.support_team_id,
    NULL,
    'Laptop layar berkedip saat membuka aplikasi ERP',
    'Sejak pagi layar laptop utama berkedip setiap kali membuka SAP/ERP client.',
    'INCIDENT',
    'HIGH',
    'OPEN',
    0
FROM users req
JOIN categories cat ON cat.code = 'HARDWARE'
WHERE req.username = 'req.rina'
ON CONFLICT (ticket_number) DO NOTHING;

INSERT INTO tickets (
    ticket_number, requester_id, category_id, support_team_id, assignee_id,
    title, description, ticket_type, priority, status, assigned_at, started_at, version
)
SELECT
    'TKT-202612-0002',
    req.id,
    cat.id,
    cat.support_team_id,
    ag.id,
    'Permintaan instalasi PostgreSQL dan DBeaver',
    'Mohon bantuan instalasi DBeaver untuk kebutuhan analisis data tim finance.',
    'SERVICE_REQUEST',
    'MEDIUM',
    'IN_PROGRESS',
    CURRENT_TIMESTAMP - INTERVAL '2 hours',
    CURRENT_TIMESTAMP - INTERVAL '1 hour',
    1
FROM users req
JOIN categories cat ON cat.code = 'SOFTWARE'
JOIN users ag ON ag.username = 'agent.andi'
WHERE req.username = 'req.eko'
ON CONFLICT (ticket_number) DO NOTHING;
