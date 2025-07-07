package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    @Query("""
            SELECT p
                FROM Patient p
                JOIN FETCH p.medicalOrganization
            WHERE p.userId = :userId
            """)
    List<Patient> findAllByUserIdWithOrganizationAndPerson(UUID userId);
}
