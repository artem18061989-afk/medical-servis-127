package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientBusinessServiceImpl implements PatientBusinessService {

    private final PatientService patientService;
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
    public Patient checkPatientAccess(Long patientId, UUID authenticatedUserId) {
        Patient patient = patientService.findPatientById(patientId);

        if (!patient.getUserId().equals(authenticatedUserId)) {
            log.error("User {} is not authorized to access patient with ID: {}",
                    authenticatedUserId, patientId);
            throw new AuthException("User is not authorized to access patient");
        }
        return patient;
    }

    private PersonShortDto fetchPersonData(Long personId) {
        log.debug("Successfully fetched person short dto with id: {}", personId);
        PersonShortDto personDto = personFeignClient.getPersonShortDto(personId);
        return personDto;
    }
}
