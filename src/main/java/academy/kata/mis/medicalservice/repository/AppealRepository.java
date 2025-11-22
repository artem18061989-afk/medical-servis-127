package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @EntityGraph(attributePaths = {
            "visits",
            "visits.doctor",
            "visits.medicalServicesDep",
            "visits.medicalServicesDep.medicalService"
    })
    @Query("SELECT a FROM Appeal a WHERE a.id IN " +
            "(SELECT v.appeal.id FROM Visit v WHERE v.id IN :visitsId)")
    List<Appeal> findAppealsWithFullDetailsByVisitIds(@Param("visitsId") Set<Long> visitsId);
}

