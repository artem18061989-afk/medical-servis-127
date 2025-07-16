package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserId(UUID userId);

    @Query("""
    SELECT DISTINCT p FROM Patient p
    LEFT JOIN FETCH p.appeals a
    LEFT JOIN FETCH p.medicalOrganization
    LEFT JOIN FETCH p.talons
    WHERE p.personId = :patientId
    AND (:appealId IS NULL OR a.id = :appealId)
    """)
    Patient getByPatientIdWithOrgAndAppeals(Long patientId, Long appealId);
}
