insert into test.medical_organizations (medical_organization_id)
values (1);

insert into test.departments (department_id, medical_organization_id)
values (5, 1);

insert into test.doctors (employee_id, person_id, user_id, department_id)
values (1, 101, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 5);

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (100, 'Delete Test Disease', 'DEL-100', 'ENABLE', now(), now());

insert into test.diseases_dep (id, department_id, disease_id, usable_status)
values (200, 5, 100, 'ENABLE');

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (101, 'Disease With Active Appeals', 'DEL-101', 'ENABLE', now(), now());

insert into test.diseases_dep (id, department_id, disease_id, usable_status)
values (201, 5, 101, 'ENABLE');

insert into test.patients (person_id, user_id, medical_organization_id)
values (5001, '11111111-1111-1111-1111-111111111111', 1);

insert into test.appeals (id, order_id, status, create_date, close_date, patient_id, disease_dep_id)
values (301, null, 'OPEN', current_date, null, 5001, 201);

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (102, 'Already Disabled Disease', 'DEL-102', 'DISABLE', now(), now());

insert into test.diseases_dep (id, department_id, disease_id, usable_status)
values (202, 5, 102, 'DISABLE');

insert into test.departments (department_id, medical_organization_id)
values (999, 1);

insert into test.doctors (employee_id, person_id, user_id, department_id)
values (2, 102, '22222222-2222-2222-2222-222222222222', 999);

insert into test.diseases (disease_id, name, identifier, usable_status, create_datetime, update_datetime)
values (103, 'Other Department Disease', 'DEL-103', 'ENABLE', now(), now());

insert into test.diseases_dep (id, department_id, disease_id, usable_status)
values (203, 5, 103, 'ENABLE');
