package academy.kata.mis.medicalservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;
import java.util.Set;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "departments")
public class Department {

    /**
     * replica from mis_structure_service
     */
    @Id
    @Column(name = "department_id")
    private long departmentId;

    /**
     * Доктора из отделения. Должно быть согласованно с mis-structure-service
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "department")
    private Set<Doctor> doctors;

    /**
     * заболевания закрепленные за отделением
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "department")
    private Set<DiseaseDep> diseasesDep;

    /**
     * медицинские услуги закрепленные за отделением
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "department")
    private Set<MedicalServiceDep> servicesDep;

    /**
     * медицинская организация
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_organization_id", nullable = false)
    private MedicalOrganization medicalOrganization;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Department that = (Department) o;
        return departmentId == that.departmentId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(departmentId);
    }
}










