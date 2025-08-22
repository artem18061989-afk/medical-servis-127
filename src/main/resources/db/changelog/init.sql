create sequence if not exists hibernate_sequence start with 1 increment by 1;

CREATE TABLE medical_organizations
(
    medical_organization_id BIGINT PRIMARY KEY
);

CREATE TABLE departments
(
    department_id           BIGINT PRIMARY KEY,
    medical_organization_id BIGINT NOT NULL,

    CONSTRAINT fk_departments_organization_id_on_organizations
        FOREIGN KEY (medical_organization_id) REFERENCES medical_organizations (medical_organization_id)
);

CREATE TABLE diseases
(
    disease_id      BIGINT PRIMARY KEY,
    identifier      VARCHAR(50) NOT NULL UNIQUE,
    name            VARCHAR(50) NOT NULL,
    usable_status   VARCHAR(10) NOT NULL,
    create_datetime TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    update_datetime TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

CREATE TABLE diseases_dep
(
    id            BIGSERIAL PRIMARY KEY,
    disease_id    BIGINT      NOT NULL,
    usable_status VARCHAR(10) NOT NULL,
    department_id BIGINT      NOT NULL,

    CONSTRAINT fk_diseases_dep_department_id_on_departments
        FOREIGN KEY (department_id) REFERENCES departments (department_id),
    CONSTRAINT fk_diseases_dep_disease_id_on_diseases
        FOREIGN KEY (disease_id) REFERENCES diseases (disease_id)
);

CREATE TABLE medical_services
(
    medical_service_id BIGINT PRIMARY KEY,
    identifier         VARCHAR(50) NOT NULL UNIQUE,
    name               VARCHAR(50) NOT NULL,
    usable_status      VARCHAR(10) NOT NULL,
    create_datetime    TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    update_datetime    TIMESTAMP WITHOUT TIME ZONE NOT NULL
);

CREATE TABLE medical_services_dep
(
    id                 BIGSERIAL PRIMARY KEY,
    medical_service_id BIGINT      NOT NULL,
    usable_status      VARCHAR(10) NOT NULL,
    department_id      BIGINT      NOT NULL,

    CONSTRAINT fk_medical_services_dep_department_id_on_departments
        FOREIGN KEY (department_id) REFERENCES departments (department_id),
    CONSTRAINT fk_medical_services_dep_medical_service_id_on_medical_service
        FOREIGN KEY (medical_service_id) REFERENCES medical_services (medical_service_id)
);

CREATE TABLE doctors
(
    employee_id   BIGINT PRIMARY KEY,
    person_id     BIGINT NOT NULL,
    user_id       uuid   NOT NULL,
    department_id BIGINT NOT NULL,

    CONSTRAINT fk_doctors_department_id_on_departments
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
);

CREATE TABLE patients
(
    person_id               BIGINT PRIMARY KEY,
    user_id                 uuid,
    medical_organization_id BIGINT NOT NULL,

    CONSTRAINT fk_patients_organization_id_on_organizations
        FOREIGN KEY (medical_organization_id) REFERENCES medical_organizations (medical_organization_id)
);

CREATE TABLE registrars
(
    employee_id             BIGINT PRIMARY KEY,
    person_id               BIGINT NOT NULL,
    user_id                 uuid   NOT NULL,
    medical_organization_id BIGINT NOT NULL,

    CONSTRAINT fk_registrar_organization_id_on_organizations
        FOREIGN KEY (medical_organization_id) REFERENCES medical_organizations (medical_organization_id)
);

CREATE TABLE appeals
(
    id             BIGSERIAL PRIMARY KEY,
    order_id       BIGINT,
    status         VARCHAR(10) NOT NULL,
    create_date    TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    close_date     TIMESTAMP WITHOUT TIME ZONE,
    patient_id     BIGINT      NOT NULL,
    disease_dep_id BIGINT      NOT NULL,

    CONSTRAINT fk_appeals_patient_id_on_patients
        FOREIGN KEY (patient_id) REFERENCES patients (person_id),
    CONSTRAINT fk_appeals_disease_dep_id_on_diseases
        FOREIGN KEY (disease_dep_id) REFERENCES diseases_dep (id)
);

CREATE TABLE talons
(
    id         BIGSERIAL PRIMARY KEY,
    datetime   TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    patient_id BIGINT,
    doctor_id  BIGINT NOT NULL,

    CONSTRAINT fk_talons_patient_id_on_patients
        FOREIGN KEY (patient_id) REFERENCES patients (person_id),
    CONSTRAINT fk_talons_doctor_id_on_doctors
        FOREIGN KEY (doctor_id) REFERENCES doctors (employee_id)
);

CREATE TABLE visits
(
    id         BIGSERIAL PRIMARY KEY,
    visit_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    doctor_id  BIGINT NOT NULL,
    appeal_id  BIGINT NOT NULL,

    CONSTRAINT fk_visits_doctor_id_on_doctors
        FOREIGN KEY (doctor_id) REFERENCES doctors (employee_id),
    CONSTRAINT fk_visits_appeal_id_on_appeals
        FOREIGN KEY (appeal_id) REFERENCES appeals (id)
);

CREATE TABLE visit_medical_services_dep
(
    visit_id               BIGINT NOT NULL,
    medical_service_dep_id BIGINT NOT NULL,

    CONSTRAINT fk_visit_medical_services_dep_visit_id_on_visits
        FOREIGN KEY (visit_id) REFERENCES visits (id),
    CONSTRAINT fk_visit_medical_services_dep_ms_dep_id_on_ms_dep
        FOREIGN KEY (medical_service_dep_id) REFERENCES medical_services_dep (id)
);

CREATE TABLE samples
(
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(50) NOT NULL UNIQUE,
    description    VARCHAR(100),
    disease_dep_id BIGINT      NOT NULL,

    CONSTRAINT fk_samples_disease_dep_id_on_diseases_dep
        FOREIGN KEY (disease_dep_id) REFERENCES diseases_dep (id)
);

CREATE TABLE samples_medical_services_dep
(
    sample_id              BIGINT NOT NULL,
    medical_service_dep_id BIGINT NOT NULL,

    CONSTRAINT fk_smsd_sample_id_on_samples
        FOREIGN KEY (sample_id) REFERENCES samples (id),
    CONSTRAINT fk_smsd_medical_service_dep_id_on_medical_services_dep
        FOREIGN KEY (medical_service_dep_id) REFERENCES medical_services_dep (id)
);
