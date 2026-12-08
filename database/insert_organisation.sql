-- Fictional demonstration data. Flyway applies this migration only once.
INSERT INTO organisation (name, industry, website, hr_name, hr_email, hr_phone,
 address_line, city, state, postal_code, country) VALUES
 ('Aster Demo Technologies', 'Software', 'https://example.org', 'Asha Rao',
 'asha@example.org', '+91 90000 00001', '10 Demo Park',
 'Bengaluru', 'Karnataka', '560001', 'India'),
 ('Meridian Demo Analytics', 'Data Analytics', NULL, 'Dev Kumar',
 'dev@example.org', '+91 90000 00002', '25 Sample Road',
 'Mysuru', 'Karnataka', '570001', 'India'),
 ('Orchid Demo Research', 'Research', NULL, 'Meera Shah',
 'meera@example.org', '+91 90000 00003', '4 Example Avenue',
 'Pune', 'Maharashtra', '411001', 'India');
