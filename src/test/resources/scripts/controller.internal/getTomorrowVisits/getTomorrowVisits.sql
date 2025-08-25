INSERT INTO medical_organizations (medical_organization_id)
VALUES (1),(2);


INSERT INTO departments (department_id, medical_organization_id)
VALUES (10, 1),(11, 1),(20, 2),(21, 2);


INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (100, 101, '00000000-0000-0000-0000-000000000100', 10),
       (101, 102, '00000000-0000-0000-0000-000000000101', 11),
       (102, 103, '00000000-0000-0000-0000-000000000102', 20),
       (103, 104, '00000000-0000-0000-0000-000000000103', 21),
       (104, 105, '00000000-0000-0000-0000-000000000104', 10);


INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES (201, '00000000-0000-0000-0000-000000000201', 1),
       (202, '00000000-0000-0000-0000-000000000202', 1),
       (203, '00000000-0000-0000-0000-000000000203', 2),
       (204, '00000000-0000-0000-0000-000000000204', 2),
       (205, '00000000-0000-0000-0000-000000000205', 2);


INSERT INTO talons (datetime, patient_id, doctor_id)
VALUES (NOW()::date + INTERVAL '1 day' + TIME '09:00', 201, 100),
       (NOW()::date + INTERVAL '1 day' + TIME '09:30', 202, 101),
       (NOW()::date + INTERVAL '1 day' + TIME '10:00', 203, 102),
       (NOW()::date + INTERVAL '1 day' + TIME '10:30', 204, 103),
       (NOW()::date + INTERVAL '1 day' + TIME '11:00', 205, 104);

-- Неактуальные (вчерашние)
INSERT INTO talons (datetime, patient_id, doctor_id)
VALUES (NOW()::date - INTERVAL '1 day' + TIME '09:00', 201, 100),
       (NOW()::date - INTERVAL '1 day' + TIME '09:30', 202, 101),
       (NOW()::date - INTERVAL '1 day' + TIME '10:00', 203, 102),
       (NOW()::date - INTERVAL '1 day' + TIME '10:30', 204, 103),
       (NOW()::date - INTERVAL '1 day' + TIME '11:00', 205, 104);
