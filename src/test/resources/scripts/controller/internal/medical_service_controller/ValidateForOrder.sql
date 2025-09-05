TRUNCATE TABLE visits CASCADE;
TRUNCATE TABLE appeals CASCADE;
TRUNCATE TABLE doctors CASCADE;
TRUNCATE TABLE patients CASCADE;
TRUNCATE TABLE diseases_dep CASCADE;
TRUNCATE TABLE diseases CASCADE;
TRUNCATE TABLE departments CASCADE;
TRUNCATE TABLE medical_organizations CASCADE;

-- 1. Медицинские организации
INSERT INTO medical_organizations (medical_organization_id)
VALUES (1), (2);

-- 2. Отделения
INSERT INTO departments(department_id, medical_organization_id)
VALUES (10, 1),
       (11, 1),
       (12, 2);

-- 3. Болезни (сначала!)
INSERT INTO diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
VALUES
    (21, 'Disease 21', 'identifier21', 'ENABLE', NOW(), NOW()),
    (26, 'Disease 26', 'identifier26', 'ENABLE', NOW(), NOW()),
    (27, 'Disease 27', 'identifier27', 'ENABLE', NOW(), NOW());

-- 4. Связи болезней с отделениями
INSERT INTO diseases_dep(id, disease_id, usable_status, department_id)
VALUES
    (36, 26, 'ENABLE', 10),
    (37, 27, 'ENABLE', 11),
    (38, 26, 'ENABLE', 12),
    (40, 21, 'ENABLE', 11);

-- 5. Пациенты
INSERT INTO patients(PERSON_ID, USER_ID, MEDICAL_ORGANIZATION_ID)
VALUES
    (150, 'def6ad34-fb99-4a28-bafe-29287dd5e8eb', 1),
    (151, 'ed9409fc-965d-4c8d-8ab0-b24d33798107', 2);

-- 6. Врачи
INSERT INTO doctors(employee_id, person_id, user_id, department_id)
VALUES
    (1001, 2001, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 10),
    (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10);

-- 7. Обращения
INSERT INTO appeals(id, order_id, status, create_date, close_date, patient_id, disease_dep_id)
VALUES
    (51, NULL, 'OPEN',   '2025-06-04', NULL, 150, 36),
    (52, NULL, 'CLOSED', '2025-05-10', '2025-05-10', 150, 40),
    (53, NULL, 'CLOSED', '2025-05-30', '2025-06-17', 150, 36),
    (58, NULL, 'CLOSED',   '2025-05-10', '2025-08-19', 151, 38);

-- 8. Визиты
INSERT INTO visits(id, visit_time, doctor_id, appeal_id)
VALUES
    (61, '2025-06-04 19:29:01.315459', 1001, 51),
    (62, '2025-05-10 19:29:01.392152', 1001, 52),
    (63, '2025-05-30 19:29:01.425105', 1001, 53),
    (65, '2025-06-17 19:29:01.469221', 1002, 53);