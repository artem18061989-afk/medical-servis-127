
-- Создание таблицы medical_organizations
CREATE TABLE IF NOT EXISTS medical_organizations (medical_organization_id BIGINT PRIMARY KEY);

-- Создание таблицы patients
CREATE TABLE IF NOT EXISTS patients (
                patient_id BIGSERIAL PRIMARY KEY,
                person_id BIGINT NOT NULL,
                user_id UUID NOT NULL,
                medical_organization_id BIGINT NOT NULL,
                FOREIGN KEY (medical_organization_id) REFERENCES medical_organizations (medical_organization_id)
    );


-- Вставка данных в medical_organizations
INSERT INTO medical_organizations (medical_organization_id)
VALUES
    (1),
    (2),
    (3);

-- Вставка данных в patients
INSERT INTO patients (person_id, user_id, medical_organization_id)
VALUES
    (101, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 1),
    (102, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 2),
    (103, '0e8e16b9-a474-41f6-9d78-0fe41e6aa564', 3);