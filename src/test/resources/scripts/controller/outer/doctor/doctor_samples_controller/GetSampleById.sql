-- Организация и отделение
INSERT INTO medical_organizations (medical_organization_id) VALUES (1);
INSERT INTO departments (department_id, medical_organization_id) VALUES (10, 1);
INSERT INTO departments (department_id, medical_organization_id) VALUES (20, 1); -- Другое отделение

-- Диагноз с ENABLE статусом из общего справочника
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (1, 'DIS-001', 'Disease', 'ENABLE', NOW(), NOW());

-- Диагноз с DISABLE статусом из общего справочника
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (2, 'DIS-002', 'Disabled Disease', 'DISABLE', NOW(), NOW());

-- Диагнозы из справочника подразделения
INSERT INTO diseases_dep (id, disease_id, department_id, usable_status) VALUES (100, 1, 10, 'ENABLE');
INSERT INTO diseases_dep (id, disease_id, department_id, usable_status) VALUES (101, 2, 10, 'ENABLE');
-- Диагноз из отделения, отличного от отделения доктора
INSERT INTO diseases_dep (id, disease_id, department_id, usable_status) VALUES (102, 1, 20, 'ENABLE');

-- Шаблоны лечения диагнозов валидные
INSERT INTO samples (id, name, description, disease_dep_id) VALUES (1, 'Sample 1', 'Desc 1', 100);
INSERT INTO samples (id, name, description, disease_dep_id) VALUES (2, 'Sample 2', 'Desc 2', 100);

-- Шаблон, содержащий диагноз со статусом DISABLE в diseases
INSERT INTO samples (id, name, description, disease_dep_id) VALUES (3, 'Disabled Sample', 'Should be unavailable', 101);
-- Шаблон из отделения, отличного от отделения доктора
INSERT INTO samples (id, name, description, disease_dep_id) VALUES (4, 'Sample from Other Dep', 'Desc for other dep', 102);

-- Доктор
INSERT INTO doctors (employee_id, person_id, user_id, department_id)
VALUES (1002, 2002, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 10);

-- Медицинские услуги для проверки фильтрации
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime)
VALUES (50, 'SRV-001', 'Therapy', 'ENABLE', NOW(), NOW());

INSERT INTO medical_services_dep (id, medical_service_id, department_id, usable_status)
VALUES (50, 50, 10, 'ENABLE');

INSERT INTO samples_medical_services_dep (sample_id, medical_service_dep_id)
VALUES (1, 50);