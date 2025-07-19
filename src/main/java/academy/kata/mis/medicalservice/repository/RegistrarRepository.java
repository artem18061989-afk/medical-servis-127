package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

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
}