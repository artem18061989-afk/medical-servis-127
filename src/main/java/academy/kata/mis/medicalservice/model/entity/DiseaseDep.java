package academy.kata.mis.medicalservice.model.entity;

import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

/**
 * Заболевание. Создается для каждого отделения на основе справочника
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "diseases_dep")
public class DiseaseDep {

    /**
     * id генерируется тут
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * заболевание из спраавочника
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_id", nullable = false)
    private Disease disease;

    /**
     * статус видимости заболевания для врачей
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "usable_status", nullable = false)
    private UsableStatus usableStatus;

    /**
     * обращения в которых лечили это заболевание
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "diseaseDep")
    private Set<Appeal> appeals;

    /**
     * черновики лечения заболевания
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "diseaseDep")
    private Set<Sample> samples;

    /**
     * отделение которое лечит это заболевание
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    public DiseaseDep(Disease disease, UsableStatus usableStatus, Department department) {
        this.disease = disease;
        this.usableStatus = usableStatus;
        this.department = department;
    }
}
