package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.exception.PatientNotFoundException;
import academy.kata.mis.medicalservice.repository.PatientRepository;
import academy.kata.mis.medicalservice.service.PatientService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;
    private final PersonFeignClient personFeignClient;

    @Override
    public GetCurrentPatientInfoResp getCurrentPatientInfo(Patient patient) {
        PersonShortDto personShortDto = fetchPersonData(patient.getPersonId());
        PatientShortDto patientShortDto = PatientShortDto
                .builder()
                .patientId(patient.getPersonId())
                .person(personShortDto)
                .build();
        return new GetCurrentPatientInfoResp(patientShortDto);
    }

    @Override
    public Patient findPatientById(Long patientId) {
        return patientRepository.findById(patientId).orElseThrow(
                () -> new PatientNotFoundException(String.format("Patient with id not found"))
        );
    }

    @Override
    public Patient findPatientByUserId(UUID authenticatedUserId) {
        return patientRepository.findByUserId(authenticatedUserId).orElseThrow(
                () -> new PatientNotFoundException(("Patient with id not found"))
        );
    }

    private PersonShortDto fetchPersonData(Long personId) {
        log.debug("Successfully fetched person short dto with id: {}", personId);
        PersonShortDto personDto = personFeignClient.getPersonShortDto(personId);
        return personDto;
    }
}
