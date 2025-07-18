insert into medical_organizations (medical_organization_id)
values (1),
       (2)
;


insert into departments (department_id, medical_organization_id)
values (10, 1),
       (11, 1),
       (12, 2)
;

insert into diseases(disease_id, identifier, name, usable_status, create_datetime, update_datetime)
values (100, 'identifier10', 'name10', 'ENABLE', NOW(), NOW()),
       (101, 'identifier11', 'name11', 'ENABLE', NOW(), NOW()),
       (102, 'identifier12', 'name12', 'ENABLE', NOW(), NOW()),
       (103, 'identifier13', 'name13', 'ENABLE', NOW(), NOW()),
       (104, 'identifier14', 'name14', 'ENABLE', NOW(), NOW()),
       (105, 'identifier15', 'name15', 'ENABLE', NOW(), NOW()),
       (106, 'identifier16', 'name16', 'ENABLE', NOW(), NOW())
;

insert into diseases_dep(id, disease_id, usable_status, department_id)
values (1000, 100, 'ENABLE', 10),
       (1001, 101, 'ENABLE', 10),
       (1002, 102, 'ENABLE', 10),
       (1003, 103, 'ENABLE', 10),
       (1004, 104, 'ENABLE', 10),
       (1005, 105, 'ENABLE', 11),
       (1006, 106, 'ENABLE', 11),
       (1007, 100, 'ENABLE', 11),
       (1008, 101, 'ENABLE', 11),
       (1009, 102, 'ENABLE', 12),
       (1010, 103, 'ENABLE', 12),
       (1011, 104, 'ENABLE', 12),
       (1012, 105, 'ENABLE', 12)
;

insert into doctors(employee_id, person_id, user_id, department_id)
values (10001, 20001, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 10),
       (10002, 20002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10),
       (10003, 20002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10),
       (10004, 20002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 11),
       (10005, 20003, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 12)
;