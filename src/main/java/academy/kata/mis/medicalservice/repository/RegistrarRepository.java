package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistrarRepository extends JpaRepository<Registrar, Long> {

    @Query("""
            SELECT r
                FROM Registrar r
                JOIN FETCH r.medicalOrganization mo
                JOIN FETCH mo.departments
            WHERE r.employeeId = :employeeId
            """)
    Optional<Registrar> findByEmployeeIdWithMedAndDep(long employeeId);

    List<Registrar> findRegistrarsByUserId(UUID userId);

    @Query("SELECT r FROM Registrar r WHERE r.employeeId = :employeeId")
    Optional<Registrar> findByEmployeeId(@Param("employeeId") Long employeeId);

    @Query("SELECT r.personId FROM Registrar r WHERE r.employeeId = :employeeId")
    Optional<Long> getPersonId(@Param("employeeId") Long employeeId);

    @Query("SELECT r.medicalOrganization.medicalOrganizationId FROM Registrar r WHERE r.employeeId = :employeeId")
    Optional<Long> getMedicalOrganizationId(@Param("employeeId") Long employeeId);

}
