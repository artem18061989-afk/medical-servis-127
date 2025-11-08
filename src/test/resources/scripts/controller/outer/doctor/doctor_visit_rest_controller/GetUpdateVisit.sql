-- Медицинская организация
INSERT INTO medical_organizations (medical_organization_id)
VALUES (100);

-- Отделения
INSERT INTO departments (department_id, medical_organization_id)
VALUES (3001, 100), (3002, 100); -- другое отделение

-- Пациент
INSERT INTO patients (person_id, medical_organization_id)
VALUES (2001, 100);

-- Доктор
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1002, 1002, '123e4567-e89b-12d3-a456-426614174000', 3001);

-- Заболевание
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'FLU-001', 'Грипп', 'ENABLE', NOW(), NOW());

-- Заболевание в отделении
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (10, 1, 'ENABLE', 3001);

-- Медицинские услуги (правильный синтаксис для нескольких строк)
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES
    (10, 'CONS-001', 'Приём', 'ENABLE', NOW(), NOW()),
    (20, 'CONS-002', 'Приём другой отдел', 'DISABLE', NOW(), NOW()),
    (30, 'CONS-003', 'Приём2', 'DISABLE', NOW(), NOW());

-- Привязка услуги к отделению
INSERT INTO medical_services_dep (id, department_id, medical_service_id, usable_status)
VALUES
    (10, 3001, 10, 'ENABLE'),
    (20, 3002, 20, 'DISABLE'),
    (30,3001,30, 'DISABLE');

-- Обращение
INSERT INTO appeals (id, order_id, status, create_date, patient_id, disease_dep_id)
VALUES
    (1, NULL, 'OPEN', '2024-06-01', 2001, 10),
    (2, NULL, 'BLOCKED', '2024-06-02', 2001, 10);

-- Визит
INSERT INTO visits (id, visit_time, doctor_id, appeal_id)
VALUES
    (1, '2024-06-01 10:00:00', 1002, 1),
    (2, '2024-06-02 11:00:00', 1002, 2);

-- Связь визита с услугой
INSERT INTO visit_medical_services_dep (visit_id, medical_service_dep_id)
VALUES (1, 10),
       (2, 10);