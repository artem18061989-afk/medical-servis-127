package academy.kata.mis.medicalservice.model.entity;

import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Set;

/**
 * Обращение по заболеванию
 */
@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "appeals")
public class Appeal {

    /**
     * id генерируется тут
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * replica from mis-economic-service - Order.id; Счет с которым может быть связано обращение.
     */
    @Column(name = "order_id")
    private Long orderId;

    /**
     * статус
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private AppealStatus status;

    /**
     * Дата создания обращения.
     */
    @Column(name = "create_date", nullable = false)
    private LocalDate createDate;

    /**
     * Дата закрытия обращения.
     */
    @Column(name = "close_date")
    private LocalDate closeDate;

    /**
     * посещения во время которых лечилось это заболевание
     */
    @OneToMany(fetch = FetchType.LAZY, mappedBy = "appeal")
    private Set<Visit> visits;

    /**
     * пациент
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    /**
     * заболевание
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disease_dep_id", nullable = false)
    private DiseaseDep diseaseDep;
}