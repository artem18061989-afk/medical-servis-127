insert into medical_organizations (medical_organization_id)
values (1),
       (2)
;

insert into departments(department_id, medical_organization_id)
values (10, 1),
       (11, 1),
       (12, 2)
;

insert into registrars(employee_id, person_id, user_id, medical_organization_id)
values (1001, 2001, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 1),
       (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 2),
       (1003, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 1),
       (1004, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 2),
       (1005, 2003, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 1)
;
