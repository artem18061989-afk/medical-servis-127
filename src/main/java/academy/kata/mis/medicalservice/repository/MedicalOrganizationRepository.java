package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.MedicalOrganization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalOrganizationRepository extends JpaRepository<MedicalOrganization, Long> {

}
