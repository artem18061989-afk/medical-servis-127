package academy.kata.mis.medicalservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;
import java.util.UUID;

/**
 * пациент
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "patients")
public class Patient {

    /**
     * replica from mis_person_service - Person.id
     */
    @Id
    @Column(name = "person_id", nullable = false)
    private long personId;

    /**
     * replica from mis_auth_service - User.id
     */
    @Column(name = "user_id")
    private UUID userId;

    /**
     * талоны на которые записан пациент
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "patient")
    private Set<Talon> talons;

    /**
     * обращения пациента
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "patient")
    private Set<Appeal> appeals;

    /**
     * медицинская организация
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_organization_id", nullable = false)
    private MedicalOrganization medicalOrganization;
}
