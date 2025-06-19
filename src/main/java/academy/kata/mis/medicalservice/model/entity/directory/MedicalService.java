package academy.kata.mis.medicalservice.model.entity.directory;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Медицинская услуга. Справочник
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "medical_services")
public class MedicalService {

    /**
     * replica from mis_admin_service - MedicalService.id
     */
    @Id
    @Column(name = "medical_service_id")
    private long medicalServiceId;

    /**
     * уникальный идентификатор услуги
     */
    @Column(name = "identifier", nullable = false, unique = true)
    private String identifier;

    /**
     * название услуги
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * работает ли эта услуга
     */
    @Column(name = "usable_status", nullable = false)
    @Enumerated(value = EnumType.STRING)
    private UsableStatus usableStatus;

    /**
     * дата создания
     */
    @Column(name = "create_datetime", nullable = false)
    private LocalDateTime create;

    /**
     * дата последнего изменения
     */
    @Column(name = "update_datetime", nullable = false)
    private LocalDateTime update;

    /**
     * медицинские услуги созданные для отделения на основе справочника
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "medicalService")
    private Set<MedicalServiceDep> medicalServicesDep;
}
