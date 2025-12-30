package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MedicalServiceRepository extends JpaRepository<MedicalService, Long> {

    Optional<MedicalService> findByIdentifier(String identifier);
}
