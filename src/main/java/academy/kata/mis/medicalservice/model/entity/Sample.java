package academy.kata.mis.medicalservice.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

/**
 * черновик лечения заболевания
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "samples")
public class Sample {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * имя черновика
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * комментарий
     */
    @Column(name = "description")
    private String description;

    /**
     * медицинские услуги отделения которые используется как шаблон для лечения заболевания
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "samples_medical_services_dep",
            joinColumns = @JoinColumn(name = "sample_id"),
            inverseJoinColumns = @JoinColumn(name = "medical_service_dep_id"))
    private Set<MedicalServiceDep> medicalServicesDep;

    /**
     * заболевание которое лечат в отделении
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_dep_id", nullable = false)
    private DiseaseDep diseaseDep;
}
