package academy.kata.mis.medicalservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;
import java.util.Set;

/**
 * Медицинская организация
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medical_organizations")
public class MedicalOrganization {


    /**
     * replica from mis_structure_service
     */
    @Id
    @Column(name = "medical_organization_id")
    private long medicalOrganizationId;

    /**
     * отделения этой медицинской организации
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "medicalOrganization")
    private Set<Department> departments;

    /**
     * пациенты этой медицинской организации
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "medicalOrganization")
    private Set<Patient> patients;

    /**
     * Медрегистраторы этой медицинской организации
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "medicalOrganization")
    private Set<Registrar> registrars;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MedicalOrganization that = (MedicalOrganization) o;
        return medicalOrganizationId == that.medicalOrganizationId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(medicalOrganizationId);
    }
}
