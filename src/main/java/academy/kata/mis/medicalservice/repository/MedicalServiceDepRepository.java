package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import feign.Param;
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
}