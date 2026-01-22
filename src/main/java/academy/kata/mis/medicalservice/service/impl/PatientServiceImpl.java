package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.repository.PatientRepository;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService {
    private final PatientRepository patientRepository;

    @Override
    public Optional<Patient> findPatientById(Long patientId) {
        return patientRepository.findById(patientId);
    }


    public List<Patient> findAllByUserIdWithOrganizationAndpatients(UUID userId) {
        return patientRepository.findAllByUserIdWithOrganization(userId);
    }

    @Override
    public Patient getByPatientIdWithOrgAndAppeals(Long patientId, Long appealId) {
        return patientRepository.getByPatientIdWithOrgAndAppeals(patientId, appealId);
    }

    @Override
    public Optional<Patient> findByUserId(UUID userId) {
        return patientRepository.findByUserId(userId);
    }


    @Override
    public Optional<Patient> findPatientByPersonId(Long personId) {
        return patientRepository.findPatientByPersonId(personId);
    }

    @Override
    public Patient findOnlyPatientById(Long patientId) {
        return patientRepository.findOnlyPatientById(patientId);
    }
}

