package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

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
        AND d.name ILIKE CONCAT('%', COALESCE(:diseaseName, d.name), '%')
        AND d.identifier ILIKE CONCAT(COALESCE(:identifier, d.identifier), '%')
        AND dd.usableStatus = COALESCE(:usableStatus, dd.usableStatus)
        """)
    Page<DiseaseDepDto> findByFilters(@Param("departmentId") long departmentId,
                                      @Param("diseaseName") String diseaseName,
                                      @Param("identifier") String identifier,
                                      @Param("usableStatus") UsableStatus usableStatus,
                                      Pageable pageable);

    @Query("""
        SELECT CASE WHEN COUNT(dd.id) > 0 THEN true ELSE false END
        FROM DiseaseDep dd
        WHERE dd.department.departmentId = :departmentId
          AND dd.disease.diseaseId = :diseaseId
        """)
    boolean existsByDepartmentIdAndDiseaseId(@Param("departmentId") Long departmentId,
                                             @Param("diseaseId") Long diseaseId);

    @Query("""
        SELECT dd
        FROM DiseaseDep dd
        WHERE dd.id = :id
          AND dd.department.departmentId = :departmentId
        """)
    Optional<DiseaseDep> findByIdAndDepartmentId(@Param("id") Long id,
                                                 @Param("departmentId") Long departmentId);

    @Query("""
        SELECT dd
        FROM DiseaseDep dd
        WHERE dd.department.departmentId = :departmentId
          AND dd.disease.diseaseId = :diseaseId
        """)
    Optional<DiseaseDep> findByDepartmentIdAndDiseaseId(@Param("departmentId") Long departmentId,
                                                        @Param("diseaseId") Long diseaseId);
}
