-- 1. Сначала базовые сущности без внешних ключей
INSERT INTO medical_organizations (medical_organization_id)
VALUES (1), (2);

-- 2. Отделения, которые ссылаются на медицинские организации
INSERT INTO departments(department_id, medical_organization_id)
VALUES (10, 1), (11, 1), (12, 2);

-- 3. Болезни (не зависят от других таблиц)
INSERT INTO diseases(disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES
    (1, 'identifier1', 'name1', 'ENABLE', '2025-07-04 19:29:00.505850', '2025-07-04 19:29:00.506852'),
    (2, 'identifier2', 'name2', 'ENABLE', '2025-07-04 19:29:00.757213', '2025-07-04 19:29:00.757213'),
    (3, 'identifier3', 'name3', 'ENABLE', '2025-07-04 19:29:00.765220', '2025-07-04 19:29:00.765220'),
    (4, 'identifier4', 'name4', 'ENABLE', '2025-07-04 19:29:00.775246', '2025-07-04 19:29:00.775246'),
    (5, 'identifier5', 'name5', 'ENABLE', '2025-07-04 19:29:00.784271', '2025-07-04 19:29:00.784271'),
    (6, 'identifier6', 'name6', 'ENABLE', '2025-07-04 19:29:00.793280', '2025-07-04 19:29:00.793280'),
    (7, 'identifier7', 'name7', 'ENABLE', '2025-07-04 19:29:00.801433', '2025-07-04 19:29:00.801433');

-- 4. Связи болезней с отделениями (diseases_dep)
INSERT INTO diseases_dep(id, disease_id, usable_status, department_id)
VALUES
    (1, 1, 'ENABLE', 10),
    (2, 2, 'ENABLE', 10),
    (3, 3, 'ENABLE', 10),
    (4, 4, 'ENABLE', 10),
    (5, 5, 'ENABLE', 10),
    (6, 6, 'ENABLE', 10),
    (7, 7, 'ENABLE', 11),
    (8, 6, 'ENABLE', 12),
    (9, 7, 'ENABLE', 12),
    (10, 1, 'ENABLE', 11);

-- 5. Пациенты
INSERT INTO patients(PERSON_ID, USER_ID, MEDICAL_ORGANIZATION_ID)
VALUES
    (150, 'def6ad34-fb99-4a28-bafe-29287dd5e8eb', 1),
    (151, 'ed9409fc-965d-4c8d-8ab0-b24d33798107', 1),
    (152, '897e72d4-dbb6-416f-90d7-023e1bd8309c', 1),
    (153, 'fd1e4377-cbcb-4bb5-a201-8c6a4d6040d2', 1),
    (154, 'd9315b35-720b-4583-b164-c3cb08dcf6b9', 1);

-- 6. Врачи (должны ссылаться на существующие отделения)
INSERT INTO doctors(employee_id, person_id, user_id, department_id)
VALUES
    (1001, 2001, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 10),
    (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10),
    (1003, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10),
    (1004, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 11),
    (1005, 2003, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 12);

-- 7. Обращения (appeals) - должны ссылаться на существующие disease_dep_id
INSERT INTO appeals(id, order_id, status, create_date, close_date, patient_id, disease_dep_id)
VALUES
    (1, NULL, 'OPEN', '2025-06-04 00:00:00.000000', NULL, 150, 6),  -- Исправлено на существующий disease_dep_id=6
    (2, NULL, 'CLOSED', '2025-05-10 00:00:00.000000', '2025-05-10 00:00:00.000000', 150, 10),  -- Теперь disease_dep_id=10 существует
    (3, NULL, 'CLOSED', '2025-05-30 00:00:00.000000', '2025-06-17 00:00:00.000000', 150, 6),
    (4, NULL, 'CLOSED', '2025-05-11 00:00:00.000000', '2025-06-07 00:00:00.000000', 150, 7),
    (5, NULL, 'CLOSED', '2025-05-13 00:00:00.000000', '2025-06-08 00:00:00.000000', 151, 6),
    (6, NULL, 'CLOSED', '2025-05-12 00:00:00.000000', '2025-05-12 00:00:00.000000', 151, 10),
    (7, NULL, 'CLOSED', '2025-05-15 00:00:00.000000', '2025-06-09 00:00:00.000000', 151, 8),
    (8, NULL, 'OPEN', '2025-05-10 00:00:00.000000', NULL, 150, 8);

-- 8. Визиты (последние, так как ссылаются на обращения и врачей)
INSERT INTO visits(id, visit_time, doctor_id, appeal_id)
VALUES
    (1, '2025-06-04 19:29:01.315459', 1001, 1),
    (2, '2025-05-10 19:29:01.392152', 1001, 2),
    (3, '2025-05-30 19:29:01.425105', 1001, 3),
    (4, '2025-06-17 19:29:01.443152', 1001, 3),
    (5, '2025-06-17 19:29:01.469221', 1002, 3),
    (6, '2025-05-11 19:29:01.492282', 1002, 4),
    (7, '2025-06-07 19:29:01.523288', 1001, 4);

