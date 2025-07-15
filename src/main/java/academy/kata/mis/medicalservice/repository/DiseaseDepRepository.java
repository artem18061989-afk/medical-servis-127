package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DiseaseDepRepository extends JpaRepository<DiseaseDep, Long> {
    @Query("""
        SELECT NEW academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto(
            dd.id,
            d.diseaseId,
            d.name,
            d.identifier,
            dd.usableStatus
        )
        FROM DiseaseDep dd
        JOIN dd.disease d
        WHERE dd.department.departmentId = :departmentId
        AND d.name LIKE CONCAT('%', COALESCE(:diseaseName, d.name), '%')
        AND d.identifier LIKE CONCAT('%', COALESCE(:identifier, d.identifier), '%')
        AND dd.usableStatus = COALESCE(:usableStatus, dd.usableStatus)
        """)
    Page<DiseaseDepDto> findByFilters(@Param("departmentId") long departmentId,
                                      @Param("diseaseName") String diseaseName,
                                      @Param("identifier") String identifier,
                                      @Param("usableStatus") UsableStatus usableStatus,
                                      Pageable pageable);
}