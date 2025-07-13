insert into medical_organizations (medical_organization_id)
values (1),
       (2)
;

insert into patients(person_id, user_id, medical_organization_id)
values (10, '6829e2d3-0fd9-4005-9215-6a94a44cdcaa', 1),
       (11, '780e70be-c901-4deb-8baa-9f58ba4a39d2', 1),
       (12, 'a46b1d5f-046a-4cc8-9d2f-aadefc38d6d1', 2),
       (13, 'c6d17f97-b514-4771-8bb9-9829c91bb4ab', 1),
       (14, '781567c5-ddb0-4e83-9f98-1b3f15206f39', 2)
;