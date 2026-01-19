package academy.kata.mis.medicalservice.model.entity;

import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

/**
 * Медицинская услуга. Создается для каждого отделения на основе справочника
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medical_services_dep")
public class MedicalServiceDep {

    /**
     * id генерируется тут
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * медицинская услуга из спраавочника
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medical_service_id", nullable = false)
    private MedicalService medicalService;

    /**
     * статус видимости медицинской услуги для врачей
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "usable_status", nullable = false)
    private UsableStatus usableStatus;

    /**
     * услуга может использоваться в разных посещениях
     */
    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "medicalServicesDep")
    private Set<Visit> visits;

    /**
     * услуга может использоваться в разных шаблонах
     */
    @ManyToMany(fetch = FetchType.LAZY, mappedBy = "medicalServicesDep")
    private Set<Sample> doctorSamples;

    /**
     * связь услуги с отделением
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
}


