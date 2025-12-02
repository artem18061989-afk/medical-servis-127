package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import org.apache.kafka.common.quota.ClientQuotaAlteration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface AppealRepository extends JpaRepository<Appeal, Long> {
    @EntityGraph(attributePaths = {
            "visits",
            "visits.doctor",
            "diseaseDep",
            "diseaseDep.disease"
    })
    @Query("SELECT a FROM Appeal a WHERE a.id = :appealId")
    Appeal getAppealWithDiseaseDepAndDiseasesAndVisitsByAppealId(Long appealId);

    Page<Appeal> findByPatientPersonIdAndStatus(Long patientId, AppealStatus status, Pageable pageable);

    @Query("SELECT DISTINCT v.visitTime FROM Visit v WHERE v.appeal.id = :appealId")
    Set<LocalDateTime> findVisitTimesByAppealId(@Param("appealId") Long appealId);

    @Query("SELECT a.id FROM Appeal a " +
            "JOIN a.patient p " +
            "WHERE a.id IN :appealIds " +
            "AND p.medicalOrganization.medicalOrganizationId != :organizationId")
    List<Long> findAppealIdsNotBelongingToOrganization(
            @Param("appealIds") Set<Long> appealIds,
            @Param("organizationId") Long organizationId);

    @Query("SELECT DISTINCT a FROM Appeal a " +
            "LEFT JOIN FETCH a.diseaseDep " +
            "LEFT JOIN FETCH a.patient p " +
            "LEFT JOIN FETCH p.medicalOrganization " +
            "LEFT JOIN FETCH a.visits v " +
            "LEFT JOIN FETCH v.medicalServicesDep msd " +
            "LEFT JOIN FETCH msd.medicalService ms " +
            "WHERE a.id = :id")
    Optional<Appeal> findByIdWithFullVisitDetails(@Param("id") Long appealId);

    @Query("""
            SELECT DISTINCT a FROM Appeal a
                        JOIN FETCH a.visits v
                        JOIN FETCH v.doctor
                        JOIN FETCH v.medicalServicesDep msd
                        JOIN FETCH msd.medicalService
                        WHERE v.id IN :visitsId
            """)
    List<Appeal> findAppealsWithFullDetailsByVisitIds(@Param("visitsId") Set<Long> visitsId);

    // Считаем обращения, СОЗДАННЫЕ в периоде
    @Query("""
        SELECT a.patient.medicalOrganization.medicalOrganizationId, COUNT(a.id)
        FROM Appeal a
        WHERE EXISTS (
            SELECT 1 FROM Visit v
            WHERE v.appeal = a
              AND v.doctor.employeeId IN :doctorsId
              AND v.visitTime >= :startTime
              AND v.visitTime < :endTime
        )
          AND a.createDate >= :startDate
          AND a.createDate <= :endDate
        GROUP BY a.patient.medicalOrganization.medicalOrganizationId
    """)
    List<Object[]> countCreatedByOrganization(
            @Param("doctorsId") List<Long> doctorsId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime")   LocalDateTime endTime,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate);

    // Считаем обращения, ЗАКРЫТЫЕ в периоде
    @Query("""
        SELECT a.patient.medicalOrganization.medicalOrganizationId, COUNT(DISTINCT a.id)
        FROM Appeal a
        WHERE EXISTS (
            SELECT 1 FROM Visit v
            WHERE v.appeal = a
              AND v.doctor.employeeId IN :doctorsId
              AND v.visitTime >= :startTime
              AND v.visitTime < :endTime
        )
          AND a.closeDate >= :startDate
          AND a.closeDate <= :endDate
        GROUP BY a.patient.medicalOrganization.medicalOrganizationId
    """)
    List<Object[]> countClosedByOrganization(
            @Param("doctorsId") List<Long> doctorsId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime")   LocalDateTime endTime,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate);


    @Query("""
            SELECT COUNT(a.id) > 0
            FROM Appeal a
            WHERE a.diseaseDep.id = :diseaseDepId
            """)
    boolean existsAnyAppealsByDiseaseDepId(@Param("diseaseDepId") Long diseaseDepId);

    @Query("""
            SELECT a FROM Appeal a 
            LEFT JOIN FETCH a.visits v
            LEFT JOIN FETCH v.medicalServicesDep msd
            LEFT JOIN FETCH msd.medicalService ms
            LEFT JOIN FETCH a.patient.personId p
            LEFT JOIN FETCH a.diseaseDep.id ddi
            LEFT JOIN FETCH a.diseaseDep.disease dd
            WHERE a.id = :appealId
            AND a.patient.personId = :personId
            
            """)
    Optional<Appeal> findAppealByPatientAndAppeal(Long appealId, Long patientId);
}
