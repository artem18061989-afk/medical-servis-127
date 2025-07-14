package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Patient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByUserId(UUID userId);

    @EntityGraph(attributePaths = {
            "appeals",
            "medicalOrganization"
    })
    @Query("SELECT p FROM Patient p WHERE p.personId= :patient_id")
    Patient getByPatientIdWithOrgAndAppeals(Long patient_id);
}
