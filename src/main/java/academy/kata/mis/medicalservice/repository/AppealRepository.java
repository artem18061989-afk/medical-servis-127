package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
}