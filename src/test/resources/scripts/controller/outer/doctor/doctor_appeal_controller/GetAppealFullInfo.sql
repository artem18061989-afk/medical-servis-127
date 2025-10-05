-- Медицинская организация
INSERT INTO medical_organizations (medical_organization_id)
VALUES (100);

-- Отделение
INSERT INTO departments (department_id, medical_organization_id)
VALUES (3001, 100);

-- Пациент
INSERT INTO patients (person_id, medical_organization_id)
VALUES (2001, 100);

-- Доктор
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1002, 5001, '123e4567-e89b-12d3-a456-426614174000', 3001);

-- Заболевание (справочник)
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'FLU-001', 'Грипп', 'ENABLE', NOW(), NOW());

-- Заболевание в отделении
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (100, 1, 'ENABLE', 3001);

-- Медицинская услуга (справочник)
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (500, 'CONS-001', 'Приём', 'ENABLE', NOW(), NOW());

-- Услуга в отделении
INSERT INTO medical_services_dep (id, medical_service_id, usable_status, department_id)
VALUES (200, 500, 'ENABLE', 3001);

-- Обращение
INSERT INTO appeals (id,order_id, status, create_date, patient_id, disease_dep_id)
VALUES (1,NULL, 'OPEN', '2024-06-01', 2001, 100);

-- Посещение
INSERT INTO visits (id,visit_time, doctor_id, appeal_id)
VALUES (300,'2024-06-01 10:00:00', 1002, 1);

-- Связь посещения и услуги
INSERT INTO visit_medical_services_dep ( visit_id,medical_service_dep_id)
VALUES ( 300,200);