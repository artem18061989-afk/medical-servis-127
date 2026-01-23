package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import feign.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MedicalServiceDepRepository extends JpaRepository<MedicalServiceDep, Long>,
        JpaSpecificationExecutor<MedicalServiceDep> {
    @Query("""
            SELECT msd 
            FROM MedicalServiceDep msd
            JOIN FETCH msd.department
            WHERE msd.id IN :ids
            """)
    List<MedicalServiceDep> findAllByIdWithDepartment(@Param("ids") List<Long> ids);

    //двойной фильтр по usableStatus - на уровне справочника и отделения
    @Query("""
                 SELECT s FROM MedicalServiceDep s
                 WHERE s.department.departmentId = :depId
                   AND (:serviceName is NULL OR LOWER (s.medicalService.name) LIKE 
                               LOWER(CONCAT('%', CAST(:serviceName AS string), '%')))
                   AND (:identifier is NULL OR LOWER (s.medicalService.identifier) LIKE 
                               LOWER(CONCAT(CAST(:identifier AS string), '%')) )
                   AND (s.medicalService.usableStatus = :usableStatus)
                   AND (s.usableStatus = :usableStatus)
            \s""")
    Page<MedicalServiceDep> findAllMedServicesByDepartmentIdWithFilters(@Param("depId") long depId,
                                                                        @Param("serviceName") String serviceName,
                                                                        @Param("identifier") String identifier,
                                                                        @Param("usableStatus") UsableStatus usableStatus,
                                                                        Pageable pageable);
}