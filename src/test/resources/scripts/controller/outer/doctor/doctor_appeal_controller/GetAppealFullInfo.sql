-- Медицинская организация
INSERT INTO medical_organizations (medical_organization_id)
VALUES (100);
INSERT INTO medical_organizations (medical_organization_id)
VALUES (200);

-- Отделение
INSERT INTO departments (department_id, medical_organization_id)
VALUES (3001, 100);

-- Пациент
INSERT INTO patients (person_id, medical_organization_id)
VALUES (2001, 100),
       (2002, 100),
       (2003, 200);

-- Доктор
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1002, 1002, '123e4567-e89b-12d3-a456-426614174000', 3001),
       (1003, 1003, '123e4567-e89b-12d3-a456-426614174001', 3001);

-- Заболевания (справочник)
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'FLU-001', 'Грипп', 'ENABLE', NOW(), NOW()),
       (2, 'ANG-001', 'Ангина', 'ENABLE', NOW(), NOW());

-- Заболевания в отделении
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (100, 1, 'ENABLE', 3001), -- грипп
       (101, 2, 'ENABLE', 3001); -- ангина

-- Медицинские услуги (справочник)
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (500, 'CONS-001', 'Приём', 'ENABLE', NOW(), NOW()),
       (501, 'ANL-001', 'Анализ', 'ENABLE', NOW(), NOW());

-- Услуги в отделении
INSERT INTO medical_services_dep (id, medical_service_id, usable_status, department_id)
VALUES (200, 500, 'ENABLE', 3001),
       (201, 501, 'ENABLE', 3001);

-- Обращения
INSERT INTO appeals (id, order_id, status, create_date, patient_id, disease_dep_id)
VALUES (1, NULL, 'OPEN', '2024-06-01', 2001, 100),
       (2, NULL, 'CLOSED', '2024-06-02', 2002, 101),
       (3, NULL, 'OPEN', '2024-06-03', 2003, 100);

-- Посещения
INSERT INTO visits (id, visit_time, doctor_id, appeal_id)
VALUES (300, '2024-06-01 10:00:00', 1002, 1),
       (301, '2024-06-02 14:00:00', 1003, 2),
       (302, '2024-06-03 11:00:00', 1002, 1);

-- Связь посещений и услуг
INSERT INTO visit_medical_services_dep (visit_id, medical_service_dep_id)
VALUES (300, 200),
       (300, 201),
       (301, 200),
       (302, 200),
       (302, 201);