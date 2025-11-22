-- Медицинская организация
INSERT INTO medical_organizations (medical_organization_id)
VALUES (100);

-- Отделения
INSERT INTO departments (department_id, medical_organization_id)
VALUES (301, 100), (302, 100); -- разные id для отделений

-- Пациент
INSERT INTO patients (person_id, medical_organization_id)
VALUES (201, 100);

-- Доктор
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1001, 201, '123e4567-e89b-12d3-a456-426614174000', 301);

-- Заболевание
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'FLU-001', 'Грипп', 'ENABLE', NOW(), NOW());

-- Заболевание в отделении
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (11, 1, 'ENABLE', 301);

-- Медицинские услуги
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES
    (101, 'CONS-001', 'Приём', 'ENABLE', NOW(), NOW()),
    (102, 'CONS-002', 'Приём другой отдел', 'DISABLE', NOW(), NOW()),
    (103, 'CONS-003', 'Приём2', 'DISABLE', NOW(), NOW());

-- Привязка услуги к отделению
INSERT INTO medical_services_dep (id, department_id, medical_service_id, usable_status)
VALUES
    (201, 301, 101, 'ENABLE'),
    (202, 302, 102, 'DISABLE'),
    (203, 301, 103, 'DISABLE');

-- Обращение
INSERT INTO appeals (id, order_id, status, create_date, patient_id, disease_dep_id)
VALUES
    (301, NULL, 'OPEN', '2024-06-01', 201, 11),
    (302, NULL, 'BLOCKED', '2024-06-02', 201, 11);

-- Визит
INSERT INTO visits (id, visit_time, doctor_id, appeal_id)
VALUES
    (401, '2024-06-01 10:00:00', 1001, 301),
    (402, '2024-06-02 11:00:00', 1001, 302);

-- Связь визита с услугой
INSERT INTO visit_medical_services_dep (visit_id, medical_service_dep_id)
VALUES
    (401, 201),
    (402, 201);