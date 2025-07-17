package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RegistrarRepository extends JpaRepository<Registrar, Long> {
    List<Registrar> findRegistrarsByUserId(UUID userId);

    @Query("""
            SELECT r
                FROM Registrar r
                JOIN FETCH r.medicalOrganization mo
                JOIN FETCH mo.departments
            WHERE r.employeeId = :employeeId
            """)
    Optional<Registrar> findByEmployeeIdWithMedAndDep(long employeeId);
}