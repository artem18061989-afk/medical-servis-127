package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
    public Patient getPatientByPersonIdAndAppealId(Long patientId, Long appealId) {
        return patientService.getPatientByPersonId(patientId,appealId);
    }


    private PersonShortDto fetchPersonData(Long personId) {
        PersonShortDto personDto = personFeignClient.getPersonShortDto(personId);
        log.debug("Successfully fetched person DTO with ID: {}", personId);
        return personDto;
    }
}
