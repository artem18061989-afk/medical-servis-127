package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Appeal;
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
    @Query("SELECT a FROM Appeal a WHERE a.id = :appeal_id")
    Appeal getAppealWithDiseaseDepAndDiseasesAndVisitsByAppealId(Long appeal_id);
}
