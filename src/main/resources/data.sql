INSERT INTO employee (email, name, active, password, created_at)
SELECT 'admin@admin.com',
       '관리자',
       1,
       '$2a$10$IkN2EMVAW6j92oQvDeOBZ.of.9EVBSU8orHn9.odMJvnIC9.zF3T2',
       NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM employee WHERE email = 'admin@admin.com'
);