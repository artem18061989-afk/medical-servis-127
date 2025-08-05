insert into medical_organizations (medical_organization_id)
values (1),
       (2);

insert into departments (department_id, medical_organization_id)
values (11, 1),
       (12, 2);

insert into patients (person_id, user_id, medical_organization_id)
values (101, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 1),
       (102, 'a0d0d6dd-0000-4000-bbbb-123456789abc', 2);

insert into doctors (employee_id, person_id, user_id, department_id)
values (1001, 101, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 11),
       (1002, 102, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 12);

insert into talons (id, doctor_id, datetime, patient_id)
values (10001, 1001, '2025-08-01T10:00:00', null),
       (10002, 1001, '2025-08-01T11:00:00', null),
       (10003, 1001, '2025-08-02T12:00:00', null),
       (10004, 1001, '2025-08-02T13:00:00', null),
       (10007, 1001, '2025-08-03T10:00:00', null),
       (10008, 1001, '2025-08-03T11:00:00', null),
       (10009, 1001, '2025-08-04T12:00:00', null),
       (10005, 1002, '2025-07-29T11:00:00', 102),
       (10006, 1002, '2025-08-29T12:00:00', 102);

