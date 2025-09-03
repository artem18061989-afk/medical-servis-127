insert into medical_organizations (medical_organization_id)
values (1),
       (2);

insert into departments (department_id, medical_organization_id)
values (11, 1),
       (12, 2);

insert into patients (person_id, user_id, medical_organization_id)
values (101, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 1),
       (102, 'aaaaaaaa-0000-4000-bbbb-123456789abc', 2),
       (103, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 1),
       (104, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 2),
       (105, 'dddddddd-3333-4000-bbbb-123456789abc', 1),
       (106, 'aaaaaaaa-0000-4000-bbbb-123456789abc', 1),
       (107, 'aaaaaaaa-0000-4000-bbbb-123456789abc', 1);

insert into doctors (employee_id, person_id, user_id, department_id)
values (1001, 201, '31c2cd49-939a-4227-ae8e-c95b0a4456b6', 11),
       (1002, 202, 'cccccccc-2222-4000-bbbb-123456789abc', 12);

insert into talons (id, doctor_id, datetime, patient_id)
values (10001, 1001, '2099-01-01T23:59:00', null),
       (10002, 1001, '2099-01-02T10:00:00', 102),
       (10003, 1001, '2020-01-01T10:00:00', null),
       (10004, 1001, NOW() + interval '10 minutes', null),
       (10005, 1002, '2099-01-03T10:00:00', null),
       (10006, 1001, '2099-01-04T10:00:00', 105),
       (10007, 1001, NOW() + interval '10 minutes', null),
       (10008, 1001, NOW() + interval '40 minutes', 107);

