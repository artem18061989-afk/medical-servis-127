ALTER TABLE test.registrars drop constraint if exists fk_registrar_organization_id_on_organizations;
ALTER TABLE test.registrars drop constraint if exists fk_registrar_organization_id_on_organizations_test;
ALTER TABLE test.registrars
    ADD CONSTRAINT fk_registrar_organization_id_on_organizations_test
        FOREIGN KEY (medical_organization_id) REFERENCES test.medical_organizations (medical_organization_id);

insert into medical_organizations (medical_organization_id)
values (1),
       (2);


insert into registrars (employee_id, person_id, user_id, medical_organization_id)
values (1001, 2001, 'e93b14f7-8a4c-42e1-9e61-f0c48b7a2d1e', 2),
       (1002, 2002, '47d1a8b2-6c3e-45f9-8b25-3a0e9f2c7b6d', 1),
       (1003, 2003, 'b29f4a84-7f67-11ee-b962-0242ac120002', 1),
       (1004, 2004, '1e1aa8b0-3e93-4d23-b0e1-5c8f3d1a6f7a', 2),
       (1005, 2005, 'f4c7e9d3-2a8b-46f1-9d0a-e5b3c8a2f6d1', 2),
       (1006, 2006, 'c5d2e8f7-a1b3-4c6d-8e9f-0a2b3c4d5e6f', 1);