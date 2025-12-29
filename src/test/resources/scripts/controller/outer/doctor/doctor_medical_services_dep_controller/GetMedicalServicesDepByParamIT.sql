-- мед. организации
INSERT INTO medical_organizations (medical_organization_id)
VALUES (11),
       (12),
       (13),
       (14),
       (15);

-- отделения
INSERT INTO departments (department_id, medical_organization_id)
VALUES (21, 11),
       (22, 12),
       (23, 13),
       (24, 14),
       (25, 15);

-- несколько докторов
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1, 1, 'ac9360fd-75ba-46c1-81dd-b9f54962ac01', 21),
       (2, 2, 'ac9360fd-75ba-46c1-81dd-b9f54962ac02', 21),
       (3, 3, 'ac9360fd-75ba-46c1-81dd-b9f54962ac03', 22),
       (4, 4, 'ac9360fd-75ba-46c1-81dd-b9f54962ac04', 23),
       (5, 5, 'ac9360fd-75ba-46c1-81dd-b9f54962ac05', 23),
       (9, 9, 'ac9360fd-75ba-46c1-81dd-b9f54962ac05', 23),
       (10, 10, 'ac9360fd-75ba-46c1-81dd-b9f54962ac05', 24),
       (11, 11, 'ac9360fd-75ba-46c1-81dd-b9f54962ac11', 25);

-- медицинские услуги
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (31, 'BLFG-S43', 'Blood Analysis', 'ENABLE',
        NOW(), NOW()),
       (32, 'VACC-23', 'Vaccination and travel medicine', 'ENABLE',
        NOW(), NOW()),
       (33, 'MGLH-95', 'Mental health', 'ENABLE',
        NOW(), NOW()),
       (34, 'CHRP-74', 'Chronic disease Management', 'ENABLE',
        NOW(), NOW()),
       (35, 'GHRP-65', 'Pediatric Services', 'ENABLE',
        NOW(), NOW()),
       (36, 'MINS-65', 'Minor surgical Procedures', 'DISABLE',
        NOW(), NOW()),
       (37, 'PORQ-50', 'Women''s Health Services', 'DISABLE',
        NOW(), NOW()),
       (38, 'IUTP-57', 'Primary care and family Medicine', 'ENABLE',
        NOW(), NOW()),
       (39, 'ALTT-25', 'Allergy Testing and Treatment', 'ENABLE',
        NOW(), NOW()),
       (40, 'ALTT-24', 'Allergy Testing and Treatment', 'ENABLE',
        NOW(), NOW()),
       (41, 'CACO-25', 'Cardiology Consultation', 'ENABLE',
        NOW(), NOW()),
       (42, 'XRDI-20', 'X-Ray Diagnostics', 'ENABLE',
        NOW(), NOW());


INSERT INTO medical_services_dep (id, medical_service_id, usable_status, department_id)
VALUES (51, 31, 'ENABLE', 21),
       (52, 31, 'ENABLE', 21),
       (53, 32, 'DISABLE', 21),
       (54, 33, 'DISABLE', 22),
       (55, 34, 'DISABLE', 22),
       (56, 35, 'ENABLE', 23),
       (57, 36, 'ENABLE', 23),
       (58, 38, 'ENABLE', 24),
       (59, 37, 'ENABLE', 24),
       (60, 31, 'ENABLE', 24),
       (61, 32, 'ENABLE', 24),
       (62, 35, 'DISABLE', 24),
       (63, 34, 'ENABLE', 24),
       (64, 39, 'ENABLE', 25),
       (65, 40, 'ENABLE', 25),
       (66, 41, 'ENABLE', 25),
       (67, 42, 'ENABLE', 25);