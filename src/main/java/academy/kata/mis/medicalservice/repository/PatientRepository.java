package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Patient;
import feign.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserId(UUID userId);
    @Query("""
            SELECT p
                FROM Patient p
                JOIN FETCH p.medicalOrganization
            WHERE p.userId = :userId
            """)
    List<Patient> findAllByUserIdWithOrganization(UUID userId);

    @Query("""
            SELECT DISTINCT p FROM Patient p
            LEFT JOIN FETCH p.appeals a
            LEFT JOIN FETCH p.medicalOrganization
            LEFT JOIN FETCH p.talons
            WHERE p.personId = :patientId
            AND (:appealId IS NULL OR a.id = :appealId)
            """)
    Patient getByPatientIdWithOrgAndAppeals(Long patientId, Long appealId);

    @Query("""
        SELECT p FROM Patient p
        WHERE p.personId = :personId
        """)
    Optional<Patient> findPatientByPersonId(@Param("personId") Long personId);



    @Query("""
    SELECT p FROM Patient p 
    WHERE p.personId = :patientId
    """)
    Patient findOnlyPatientById(Long patientId);
}
