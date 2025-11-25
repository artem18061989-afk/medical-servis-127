--  Мед орг
INSERT INTO medical_organizations (medical_organization_id)
VALUES (10);

-- Отделение
INSERT INTO departments (department_id, medical_organization_id)
VALUES (100, 10);

-- Заболевание
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (7000, 1000, 'ОРВИ', 'ACTIVE', NOW(), NOW());

-- Заболевание, закреплённое за отделением
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (6000, 7000, 'ENABLE', 100);

-- Пациент
INSERT INTO patients (person_id, medical_organization_id)
VALUES (5000, 10);

--  Обращения
INSERT INTO appeals (id, order_id, status, create_date, close_date, patient_id, disease_dep_id)
VALUES (4001, 5001, 'OPEN', '2024-01-10', NULL, 5000, 6000),
       (4002, 5002, 'OPEN', '2024-01-11', NULL, 5000, 6000),
       (4003, 5003, 'OPEN', '2024-01-12', NULL, 5000, 6000);

--  Врачи
INSERT INTO doctors (employee_id,person_id,user_id, department_id)
VALUES (1001, 1001,'123e4567-e89b-12d3-a456-426614174000', 100),
       (1002, 1002,'123e4567-e89b-12d3-a456-426614174001', 100),
       (1003, 1003,'123e4567-e89b-12d3-a456-426614174002', 100);

-- Медицинские услуги
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (301, 'LAB-001', 'Общий анализ крови', 'ENABLE', NOW(), NOW()),
       (302, 'CONS-101', 'Консультация терапевта', 'ENABLE', NOW(), NOW()),
       (303, 'CARD-011', 'ЭКГ', 'ENABLE', NOW(), NOW());

--  Услуги, закреплённые за отделением
INSERT INTO medical_services_dep (id, medical_service_id, usable_status, department_id)
VALUES (801, 301, 'ENABLE', 100),
       (802, 302, 'ENABLE', 100),
       (803, 303, 'ENABLE', 100);

--  Визиты
INSERT INTO visits (id, visit_time, doctor_id, appeal_id)
VALUES (2001, '2024-01-15 10:00:00', 1001, 4001),
       (2002, '2024-01-16 11:00:00', 1002, 4002),
       (2003, '2024-01-17 12:00:00', 1003, 4003);

--  Связь визитов и услуг
INSERT INTO visit_medical_services_dep (visit_id, medical_service_dep_id)
VALUES (2001, 801),
       (2001, 802),
       (2002, 802),
       (2003, 803),
       (2003, 801),
       (2003, 802);