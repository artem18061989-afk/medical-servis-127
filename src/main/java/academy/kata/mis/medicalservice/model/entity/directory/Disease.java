package academy.kata.mis.medicalservice.model.entity.directory;

import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * Заболевания. Справочник
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "diseases")
public class Disease {

    /**
     * replica from mis_admin_service - Disease.id
     */
    @Id
    @Column(name = "disease_id")
    private long diseaseId;

    /**
     * идентификатор заболевания
     */
    @Column(name = "identifier", nullable = false, unique = true)
    private String identifier;

    /**
     * название заболевания
     */
    @Column(name = "name", nullable = false)
    private String name;

    /**
     * работает ли это заболевание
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
     * копии заболевания используемые в отделениях
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "disease")
    private Set<DiseaseDep> diseasesDep;
}
