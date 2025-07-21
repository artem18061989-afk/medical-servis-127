INSERT INTO medical_organizations (medical_organization_id)
VALUES (1),
       (2)
;


INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES (10, '6829e2d3-0fd9-4005-9215-6a94a44cdcaa', 1),
       (11, '780e70be-c901-4deb-8baa-9f58ba4a39d2', 1),
       (12, 'a46b1d5f-046a-4cc8-9d2f-aadefc38d6d1', 1),
       (13, 'c6d17f97-b514-4771-8bb9-9829c91bb4ab', 2),
       (14, '781567c5-ddb0-4e83-9f98-1b3f15206f39', 2)
;

INSERT INTO departments (department_id, medical_organization_id)
VALUES (100, 1),
       (110, 1),
       (120, 2)
;

INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1001, 2001, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 100),
       (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 100),
       (1003, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 100),
       (1004, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 110),
       (1005, 2003, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 120)
;


INSERT INTO talons (id, datetime, patient_id, doctor_id)
VALUES (10000, NOW() + INTERVAL '1 day', NULL, 1001),
       (10001, NOW() + INTERVAL '10 days', NULL, 1002),
       (10002, NOW() + INTERVAL '3 days', 10, 1002),
       (10003, NOW() + INTERVAL '8 days', NULL, 1003),
       (10004, NOW() + INTERVAL '16 days', NULL, 1005)
;