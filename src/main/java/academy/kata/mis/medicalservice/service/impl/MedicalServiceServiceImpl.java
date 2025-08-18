package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.repository.MedicalServiceRepository;
import academy.kata.mis.medicalservice.service.MedicalServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicalServiceServiceImpl implements MedicalServiceService {
    private final MedicalServiceRepository medicalServiceRepository;

    @Override
    public Optional<MedicalService> findByIdentifier(String identifier) {
        return medicalServiceRepository.findByIdentifier(identifier);
    }

    @Override
    public void save(MedicalService service) {
        medicalServiceRepository.save(service);
    }
}
