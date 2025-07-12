
INSERT INTO medical_organizations (medical_organization_id)
VALUES (1), (2), (3);

INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES
    (101, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 1),
    (102, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 2),
    (103, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 3),
    (104, '0e8e16b9-a474-41f6-9d78-0fe41e6aa444', 2);