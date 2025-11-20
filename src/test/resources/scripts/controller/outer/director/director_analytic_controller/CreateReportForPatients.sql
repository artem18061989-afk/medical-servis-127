-- scripts/controller/outer/director/director_analytic_controller/CreateReportForPatients.sql

TRUNCATE TABLE visit_medical_services_dep, visits, appeals, doctors, departments, medical_organizations, patients, diseases_dep, diseases CASCADE;

-- 1. Организация
INSERT INTO medical_organizations (medical_organization_id) VALUES (1);

-- 2. Отделение
INSERT INTO departments (department_id, medical_organization_id) VALUES (1, 1);

-- 3. Заболевания
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
SELECT gs, 'DIS-' || gs, 'Disease ' || gs, 'ACTIVE', now(), now()
FROM generate_series(1, 200) gs
    ON CONFLICT DO NOTHING;

-- 4. Заболевания в отделении
INSERT INTO diseases_dep (disease_id, usable_status, department_id)
SELECT gs, 'ACTIVE', 1
FROM generate_series(1, 200) gs;

-- 5. Пациент
INSERT INTO patients (person_id, medical_organization_id) VALUES (1003, 1);

-- 6. Доктора (1-4 для отчёта, 5-8 для дополнительных обращений)
INSERT INTO doctors (employee_id, person_id, user_id, department_id) VALUES
                                                                         (1, 1001, 'ac9360fd-75ba-46c1-81dd-b9f54962aca5', 1),
                                                                         (2, 1002, '5708767e-f51f-4dac-a4c9-828446473aa4', 1),
                                                                         (3, 1003, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 1),
                                                                         (4, 1004, '04fe2814-0b70-40d5-8af4-a4f9a6d7dd3e', 1),
                                                                         (5, 1005, 'a1111111-1111-1111-1111-111111111111', 1),
                                                                         (6, 1006, 'a2222222-2222-2222-2222-222222222222', 1),
                                                                         (7, 1007, 'a3333333-3333-3333-3333-333333333333', 1),
                                                                         (8, 1008, 'a4444444-4444-4444-4444-444444444444', 1);

-- ============================================================
-- ОСНОВНЫЕ ОБРАЩЕНИЯ (ID 1-4) С ВИЗИТАМИ ОТ ДОКТОРОВ 1-4 В АВГУСТЕ
-- ============================================================
INSERT INTO appeals (id, status, create_date, close_date, patient_id, disease_dep_id)
VALUES
    (1, 'OPEN', '2025-07-01', NULL, 1003, 1),
    (2, 'OPEN', '2025-07-01', NULL, 1003, 2),
    (3, 'OPEN', '2025-07-01', NULL, 1003, 3),
    (4, 'OPEN', '2025-07-01', NULL, 1003, 4);

-- 77 визитов doctor 1 В АВГУСТЕ
INSERT INTO visits (visit_time, doctor_id, appeal_id)
SELECT '2025-08-15 10:00'::timestamp + (gs * interval '1 minute'), 1, 1
FROM generate_series(1, 77) gs;

-- 74 визита doctor 2 В АВГУСТЕ
INSERT INTO visits (visit_time, doctor_id, appeal_id)
SELECT '2025-08-16 10:00'::timestamp + (gs * interval '1 minute'), 2, 2
FROM generate_series(1, 74) gs;

-- 95 визитов doctor 3 В АВГУСТЕ
INSERT INTO visits (visit_time, doctor_id, appeal_id)
SELECT '2025-08-17 10:00'::timestamp + (gs * interval '1 minute'), 3, 3
FROM generate_series(1, 95) gs;

-- 75 визитов doctor 4 В АВГУСТЕ
INSERT INTO visits (visit_time, doctor_id, appeal_id)
SELECT '2025-08-18 10:00'::timestamp + (gs * interval '1 minute'), 4, 4
FROM generate_series(1, 75) gs;

-- ============================================================
-- 55 ОБРАЩЕНИЙ СОЗДАННЫХ В АВГУСТЕ (ID 5-59)
-- С визитами ОТ ДОКТОРОВ 1-4 В АВГУСТЕ (для EXISTS),
-- но каждое обращение имеет ТОЛЬКО ОДИН визит от ОДНОГО доктора
-- ============================================================
INSERT INTO appeals (id, status, create_date, close_date, patient_id, disease_dep_id)
SELECT
    4 + gs,
    'OPEN',
    '2025-08-01'::date + ((gs - 1) % 30),
    NULL,
    1003,
    4 + gs
FROM generate_series(1, 55) gs;

-- По 1 визиту В АВГУСТЕ от докторов 1-4 (равномерно распределяем)
INSERT INTO visits (visit_time, doctor_id, appeal_id)
SELECT
    '2025-08-20 10:00'::timestamp + ((gs - 1) * interval '5 minutes'),
    1 + ((gs - 1) % 4),
    4 + gs
FROM generate_series(1, 55) gs;

-- ============================================================
-- 94 ОБРАЩЕНИЯ ЗАКРЫТЫХ В АВГУСТЕ (ID 60-153)
-- С визитами ОТ ДОКТОРОВ 1-4 В АВГУСТЕ (для EXISTS)
-- ============================================================
INSERT INTO appeals (id, status, create_date, close_date, patient_id, disease_dep_id)
SELECT
    59 + gs,
    'CLOSED',
    '2025-07-01'::date + ((gs - 1) % 30),
    '2025-08-01'::date + ((gs - 1) % 30),
    1003,
    59 + gs
FROM generate_series(1, 94) gs;

-- По 1 визиту В АВГУСТЕ от докторов 1-4 (равномерно распределяем)
INSERT INTO visits (visit_time, doctor_id, appeal_id)
SELECT
    '2025-08-21 10:00'::timestamp + ((gs - 1) * interval '5 minutes'),
    1 + ((gs - 1) % 4),
    59 + gs
FROM generate_series(1, 94) gs;

-- ============================================================
-- ИТОГОВЫЕ ДАННЫЕ ПО ПЕРИОДУ 2025-08-01 до 2025-08-31:
-- ============================================================
-- Для запроса doctorsId=[1,2,3,4]:
-- visitsCountByDoctor:
--   doctor 1: 77 (основные) + 14 (из 55) + 24 (из 94) = 115
--   doctor 2: 74 + 14 + 24 = 112
--   doctor 3: 95 + 14 + 23 = 132
--   doctor 4: 75 + 13 + 23 = 111
-- visitsCountByDepartment: 470
-- uniquePatientsCountByOrg: 1
-- createdAppealsByOrg: 55
-- closedAppealsByOrg: 94
--
-- ДЛЯ ТЕСТОВ НУЖНО ИЗМЕНИТЬ ОЖИДАЕМЫЕ ЗНАЧЕНИЯ!