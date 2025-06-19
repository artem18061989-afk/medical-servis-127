package academy.kata.mis.medicalservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;
import java.util.UUID;

/**
 * доктор
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "doctors")
public class Doctor {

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
     * все талоны доктора
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "doctor")
    private Set<Talon> talons;

    /**
     * все посещения на которых лечил доктор
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "doctor")
    private Set<Visit> visits;

    /**
     * отделение
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
}
