insert into medical_organizations (medical_organization_id)
--если может быть несколько значений, то в тесте должно быть минимум 2 записи которые попадут в респонс
values (1),
       (2)
;

insert into departments(department_id, medical_organization_id)
values (10, 1),
       (11, 1),
       (12, 2)
;

insert into doctors(employee_id, person_id, user_id, department_id)
values (1001, 2001, '63fcae3f-ae3c-48e8-b073-b91a2af624b5', 10), --другой доктор
       (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10), --доктор в 1 организации 10 отделении
       (1003, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10), --доктор в 1 организации 10 отделении
       (1004, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 11), --доктор в 1 организации 11 отделении
       (1005, 2003, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 12) --доктор во 2 организации 12 отделении
;


