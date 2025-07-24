-- 1. Сначала создаем медицинскую организацию
INSERT INTO medical_organizations (medical_organization_id)
VALUES (1);

-- 2. Создаем отделение
INSERT INTO departments (department_id, medical_organization_id)
VALUES (10, 1);

-- 3. Создаем заболевание в справочнике
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'TEST-001', 'Test Disease', 'ENABLE', NOW(), NOW());

-- 4. Создаем связь заболевания с отделением
INSERT INTO diseases_dep (id, disease_id, department_id, usable_status)
VALUES (100, 1, 10, 'ENABLE');

-- 5. Создаем пациента
INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES (2001, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 1);

-- 6. Создаем доктора
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10);

-- 7. Создаем обращения
INSERT INTO appeals (id, patient_id, disease_dep_id, status, create_date)
VALUES
    (1, 2001, 100, 'OPEN', '2023-01-01'),
    (5, 2001, 100, 'CLOSED', '2023-02-01');