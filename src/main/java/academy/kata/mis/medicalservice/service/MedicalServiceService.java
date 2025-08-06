package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;

import java.util.Optional;

public interface MedicalServiceService {
    Optional<MedicalService> findByIdentifier(String identifier);

    void save(MedicalService service);
}
