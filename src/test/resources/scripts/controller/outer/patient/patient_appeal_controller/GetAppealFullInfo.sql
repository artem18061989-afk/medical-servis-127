insert into medical_organizations (medical_organization_id)
values (1),
       (2);

INSERT INTO departments (department_id, medical_organization_id)
VALUES (3001, 1),
       (3002, 1),
       (3003, 2);

insert into doctors(employee_id, person_id, user_id, department_id)
values (4001, 5001, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 3001),
       (4002, 5002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa565', 3001),
       (4003, 5003, '0e8e16b9-a474-41f6-9d78-0fe41e6aa566', 3001),
       (4004, 5004, '0e8e16b9-a474-41f6-9d78-0fe41e6aa567', 3001),
       (4005, 5005, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 3001);

insert into patients(person_id, user_id, medical_organization_id)
values (10, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 1),
       (11, '780e70be-c901-4deb-8baa-9f58ba4a39d2', 2),
       (12, '6829e2d3-0fd9-4005-9215-6a94a44cdcaa', 1);-- без обращений


-- Заболевания (справочник)
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'GIV-001', 'Животик болит', 'ENABLE', NOW(), NOW()),
       (2, 'PNS-001', 'Понос', 'ENABLE', NOW(), NOW());

-- Заболевания в отделении 3 отделения в каждом по 2 заболевания в последнем одно
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id)
VALUES (100, 1, 'ENABLE', 3001), -- животик болит
       (101, 2, 'ENABLE', 3001), -- понос
       (102, 1, 'ENABLE', 3002),  --  --
       (103, 2, 'ENABLE', 3003),
       (104, 2, 'ENABLE', 3003); --


-- Медицинские услуги (справочник)
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (500, 'SPR-001', 'Написать справочку', 'ENABLE', NOW(), NOW()),
       (501, 'TAB-001', 'Прописать таблеточку', 'ENABLE', NOW(), NOW());

-- Услуги в отделении  3 отделения по 2 услуги
INSERT INTO medical_services_dep (id, medical_service_id, usable_status, department_id)
VALUES (200, 500, 'ENABLE', 3001),
       (201, 501, 'ENABLE', 3001),
       (202, 500, 'ENABLE', 3002),
       (203, 501, 'ENABLE', 3002),
       (204, 500, 'ENABLE', 3003),
       (205, 501, 'ENABLE', 3003);


INSERT INTO appeals (id, order_id, status, create_date, patient_id, disease_dep_id)
VALUES (1, NULL, 'OPEN', '2024-06-01', 10, 100), --1 визит --2 визита орган1
       (2, NULL, 'CLOSED', '2024-06-02', 10, 101), --3 визита орган1
       (3, NULL, 'OPEN', '2024-06-03', 11, 103), -- без визитов орган2
       (4, NULL, 'OPEN', '2024-06-03', 11, 104); --2 визита орган2

INSERT INTO visits (id, visit_time, doctor_id, appeal_id)
VALUES (300, '2025-01-12 10:00:00', 4005, 1), --2 разные услуги
       (301, '2025-02-12 10:00:00', 4003, 2), --1усл
       (302, '2025-03-12 10:00:00', 4002, 2), --1 усл
       (303, '2025-04-12 10:00:00', 4002, 2), --1 усл
       (304, '2025-05-12 10:00:00', 4001, 4), --1 усл орган2
       (305, '2025-06-12 10:00:00', 4004, 4); --3 одинаковые услуги + 1 другая орган2

-- Связь посещений и услуг
INSERT INTO visit_medical_services_dep (visit_id, medical_service_dep_id)
VALUES (300, 200),
       (300, 201),
       (301, 200),
       (302, 202),
       (303, 203),
       (304, 205),
       (305, 204),
       (305, 205),
       (305, 205),
       (305, 205);






--один аапиал с 1 визитом 2 услуги,
-- 1 аппиал с 3 визитами 2, 2, 3 услуги
--1 аппиал без визитов
--1 аппиал с 2 визитами 1 услуга и 3 одинаковые услуги

