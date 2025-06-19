package academy.kata.mis.medicalservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

/**
 * медецинский регистратор
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "registrars")
public class Registrar {

    /**
     * replica from mis_structure_service - Employee.id
     */
    @Id
    @Column(name = "employee_id")
    private long employeeId;

    /**
     * replica from mis_person_service - Person.id
     */
    @Column(name = "person_id", nullable = false)
    private long personId;

    /**
     * replica from mis_auth_service - User.id
     */
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    /**
     * медицинская организация
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_organization_id", nullable = false)
    private MedicalOrganization medicalOrganization;
}
