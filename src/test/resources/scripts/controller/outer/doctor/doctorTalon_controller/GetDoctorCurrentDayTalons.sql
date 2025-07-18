insert into medical_organizations (medical_organization_id)
values (1),
       (2)
;

insert into departments(department_id, medical_organization_id)
values (10, 1),
       (11, 1),
       (12, 2)
;

insert into doctors(employee_id, person_id, user_id, department_id)
values (1001, 2001, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10),
       (1002, 2002, '5708767e-f51f-4dac-a4c9-828446473aa4', 10),
       (1003, 2002, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 10),
       (1004, 2002, '04fe2814-0b70-40d5-8af4-a4f9a6d7dd3e', 11),
       (1005, 2003, '4b32f6f2-add4-4700-b193-6d502105677b', 12)
;

INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES (101, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 1);

INSERT INTO talons (id, datetime, patient_id, doctor_id)
VALUES (51, '2025-07-22 11:00:00.000000', 101, 1001),
       (52, CURRENT_TIMESTAMP, 101, 1001),
       (54, CURRENT_TIMESTAMP, 101, 1001),
       (55, '2025-07-22 16:00:00.000000', NULL, 1002),
       (56, '2025-07-22 17:00:00.000000', NULL, 1002);