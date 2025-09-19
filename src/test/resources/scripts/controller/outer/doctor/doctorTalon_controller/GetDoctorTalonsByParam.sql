INSERT INTO medical_organizations (medical_organization_id)
VALUES (1),
       (2);


INSERT INTO departments (department_id, medical_organization_id)
VALUES (2, 1),
       (4, 2);

insert into doctors(employee_id, person_id, user_id, department_id)
values (101, 2001, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 2),
       (102, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 4);

INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES (1, 'cb62f28d-789c-466b-ba1d-9fe7558218ef', 1),
       (2, 'ac9360fd-75ba-46c1-81dd-b9f54962aca5', 1),
       (3, '3a81fbc8-bbde-4fcc-b026-da3427ebac21', 1),
       (4, 'faa6711a-8e44-4685-b72d-2ceedb221b67', 1),
       (5, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 1);

INSERT INTO talons (id, datetime, patient_id, doctor_id)
VALUES (51, CURRENT_TIMESTAMP, 1, 101),
       (52, CURRENT_TIMESTAMP + interval '40 minutes', 5, 101),
       (53, CURRENT_TIMESTAMP + interval '40 minutes', 3, 101),
       (54, CURRENT_TIMESTAMP + interval '1 day ', 4, 102),
       (55, CURRENT_TIMESTAMP + interval '1 day 40 minutes', 1, 101),
       (56, CURRENT_TIMESTAMP + interval '1 day 40 minutes', 3, 101),
       (57, CURRENT_TIMESTAMP + interval '2 day ', 4, 101),
       (58, CURRENT_TIMESTAMP + interval '2 day 40 minutes', 5, 101),
       (59, CURRENT_TIMESTAMP + interval '4 day ', 2, 101),
       (60, CURRENT_TIMESTAMP + interval '5 day', 3, 101),
       (61, CURRENT_TIMESTAMP + interval '5 day', 1, 101);

