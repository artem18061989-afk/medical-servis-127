package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    @Query("""
    SELECT DISTINCT d.departmentId
    FROM Patient p
    JOIN p.medicalOrganization mo
    JOIN mo.departments d
    JOIN d.doctors doc
    JOIN doc.talons t
    WHERE p.personId = :patientId
      AND t.patient IS NULL
      AND t.datetime BETWEEN :from AND :to
    """)
    Set<Long> findDepartmentIdsWithFreeTalonsByPatientIdAndDatetimeBetween(
            @Param("patientId") Long patientId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );
}

