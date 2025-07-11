package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    @Query("""
            SELECT d.departmentId
            FROM Registrar r
            JOIN r.medicalOrganization m
            JOIN m.departments d
            WHERE r.employeeId = :registrarId
            """)
    Set<Long> findDepartmentsByRegistrarId(@Param("registrarId") Long registrarId);
}

