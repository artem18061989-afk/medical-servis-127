-- НАПОЛНЕНИЕ ДОКТОРОВ И МЕД ОРГАНИЗАЦИЙ

TRUNCATE TABLE visit_medical_services_dep, visits, appeals, doctors, departments, medical_organizations, patients, diseases_dep, diseases CASCADE;

-- Таблица мед организаций (1)
INSERT INTO medical_organizations (medical_organization_id) values (1);
-- Таблица отделений (2)
INSERT INTO departments (department_id, medical_organization_id) values (1, 1),
                                                                        (2, 1);
-- Таблица докторов (5 на 2 отделения)
INSERT INTO doctors (employee_id, person_id, user_id, department_id) VALUES (1, 1, '10000000-0000-0000-0000-000000000001', 1),
                                                                            (2, 2, '10000000-0000-0000-0000-000000000002', 1),
                                                                            (3, 3, '10000000-0000-0000-0000-000000000003', 1),
                                                                            (4, 4, '10000000-0000-0000-0000-000000000004', 2),
                                                                            (5, 5, '10000000-0000-0000-0000-000000000005', 2);


-- НАПОЛНЕНИЕ ВИЗИТОВ

-- Пациент
INSERT INTO patients (person_id, user_id, medical_organization_id) VALUES (1, '10000000-0000-0000-0000-000000000099', 1);
INSERT INTO diseases (disease_id, identifier, name, usable_status, create_datetime, update_datetime) values (1, 'IDENTIFIER1', 'NAME1', '+', '1980-01-01', '1980-01-01');
INSERT INTO diseases_dep (id, disease_id, usable_status, department_id) values (1, 1, '+', 1);
INSERT INTO appeals (id, order_id, status, create_date, close_date, patient_id, disease_dep_id) values (1, 1, '+', '1980-01-01', '1980-01-01', 1, 1);


-- Услуги из справочника
INSERT INTO medical_services (medical_service_id, identifier, name, usable_status, create_datetime, update_datetime) values (1, 'IDENTIFIER1', 'NAME1', 'ENABLE', '1980-01-01', '1980-01-01'),
                                                                                                                            (2, 'IDENTIFIER2', 'NAME2', 'ENABLE', '1980-01-01', '1980-01-01'),
                                                                                                                            (3, 'IDENTIFIER3', 'NAME3', 'ENABLE', '1980-01-01', '1980-01-01');


-- Услуги на департамент на основе справочника
INSERT INTO medical_services_dep (id, medical_service_id, usable_status, department_id) values (1, 1, 'ENABLE', 1),
                                                                                               (2, 2, 'ENABLE', 1),
                                                                                               (3, 3, 'ENABLE', 1),
                                                                                               (4, 1, 'ENABLE', 2),
                                                                                               (5, 2, 'ENABLE', 2),
                                                                                               (6, 3, 'ENABLE', 2);

-- Визиты
INSERT INTO visits (id, visit_time, doctor_id, appeal_id) values (1, '2020-01-21', 1, 1),
                                                                 (2, '2020-01-21', 1, 1),
                                                                 (3, '2020-01-21', 2, 1),
                                                                 (4, '2020-01-21', 2, 1),
                                                                 (5, '2020-01-21', 4, 1),
                                                                 (6, '2020-01-21', 4, 1),
                                                                 (7, '2020-01-21', 4, 1);


-- Таблица визитов/услуг на департамент
INSERT INTO visit_medical_services_dep (visit_id, medical_service_dep_id) values (1, 1),
                                                                                 (1, 2),
                                                                                 (2, 3),
                                                                                 (3, 2),
                                                                                 (3, 3),
                                                                                 (4, 1),
                                                                                 (5, 5),
                                                                                 (5, 6),
                                                                                 (6, 4),
                                                                                 (7, 5);

















-- Наполнение визитов