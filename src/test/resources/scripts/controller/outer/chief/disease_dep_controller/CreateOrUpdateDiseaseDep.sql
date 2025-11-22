insert into test.medical_organizations (medical_organization_id)
values (1);

insert into test.departments (department_id, medical_organization_id)
values (5, 1);

insert into test.doctors (employee_id, person_id, user_id, department_id)
values (1, 101, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 5);

insert into test.departments (department_id, medical_organization_id)
values (999, 1);

insert into test.doctors (employee_id, person_id, user_id, department_id)
values (2, 102, '22222222-2222-2222-2222-222222222222', 999);

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (10, 'Test Disease', 'D-001', 'ENABLE', now(), now());

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (99, 'Disabled Disease', 'D-099', 'DISABLE', now(), now());

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (11, 'Duplicate Disease', 'D-011', 'ENABLE', now(), now());

insert into test.diseases_dep (id, disease_id, department_id, usable_status)
values (200, 11, 5, 'ENABLE');

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (407, 'Update Disease', 'D-407', 'ENABLE', now(), now());

insert into test.diseases_dep (id, disease_id, department_id, usable_status)
values (507, 407, 5, 'ENABLE');
