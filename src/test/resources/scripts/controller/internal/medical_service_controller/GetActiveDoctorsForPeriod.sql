INSERT INTO medical_organizations (medical_organization_id)
VALUES (1),
       (2);

-- Отделения
INSERT INTO departments (department_id, medical_organization_id)
VALUES (100, 1),
       (101, 1),
       (102, 2),
       (103, 2);

-- Заболевания
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'ICD-10-A00', 'Cholera', 'ACTIVE', '2024-01-01 00:00:00', '2024-01-01 00:00:00'),
       (2, 'ICD-10-A01', 'Typhoid fever', 'ACTIVE', '2024-01-01 00:00:00', '2024-01-01 00:00:00');

-- Заболевания отделений
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (1, 1, 'ACTIVE', 100),
       (2, 2, 'ACTIVE', 101);

-- Пациенты
INSERT INTO patients (person_id, medical_organization_id)
VALUES (6000, 1),
       (6001, 1),
       (6002, 2),
       (6003, 2);

-- Врачи
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1000, 5000, '123e4567-e89b-12d3-a456-426614174000', 100),
       (1001, 5001, '123e4567-e89b-12d3-a456-426614174001', 101),
       (1002, 5002, '123e4567-e89b-12d3-a456-426614174002', 102),
       (1003, 5003, '123e4567-e89b-12d3-a456-426614174003', 103);

-- Обращения
INSERT INTO appeals (id, status, create_date, patient_id, disease_dep_id)
VALUES (3000, 'ACTIVE', '2024-01-01', 6000, 1),
       (3001, 'ACTIVE', '2024-01-01', 6001, 1),
       (3002, 'ACTIVE', '2024-01-01', 6002, 2),
       (3003, 'ACTIVE', '2024-01-01', 6003, 2);

-- Посещения
INSERT INTO visits (id, visit_time, doctor_id, appeal_id)
VALUES
-- Визиты в диапазоне
(2000, '2024-01-10 09:00:00', 1000, 3000),
(2001, '2024-01-10 14:30:00', 1000, 3000),
(2002, '2024-01-11 10:15:00', 1000, 3000),
(2003, '2024-01-12 11:00:00', 1001, 3001),
(2004, '2024-01-13 16:45:00', 1001, 3001),
(2005, '2024-01-14 08:30:00', 1002, 3002),
(2006, '2024-01-15 13:20:00', 1002, 3002),
(2007, '2024-01-16 15:10:00', 1003, 3003),
(2008, '2024-01-17 17:00:00', 1003, 3003),

-- Визиты за пределами диапазона
(2009, '2024-01-09 10:00:00', 1000, 3000),
(2010, '2024-01-18 09:00:00', 1001, 3001),
(2011, '2023-12-25 11:00:00', 1002, 3002),
(2012, '2024-02-01 14:00:00', 1003, 3003);