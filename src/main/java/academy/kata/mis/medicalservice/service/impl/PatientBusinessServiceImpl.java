package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.PatientMapper;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientBusinessServiceImpl implements PatientBusinessService {
    private final PatientService patientService;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final PatientMapper patientMapper;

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
        return patientService.getPatientByPersonId(patientId, appealId);
    }


    private PersonShortDto fetchPersonData(Long personId) {
        PersonShortDto personDto = personFeignClient.getPersonShortDto(personId);
        log.debug("Successfully fetched person DTO with ID: {}", personId);
        return personDto;
    }

    @Override
    public GetCurrentUserPatientsResp getCurrentUserPatient(UUID userId) {
        List<Patient> patients = patientService.findAllByUserIdWithOrganizationAndpatients(userId);
        if (patients.isEmpty()) {
            return emptyAnswer();
        }

        Set<Long> organizationIds = patients.stream()
                .map(p -> p.getMedicalOrganization().getMedicalOrganizationId())
                .collect(Collectors.toSet());
        Map<Long, OrganizationShortDto> organizationShortDto = structureFeignClient.getOrganizationsByIds(organizationIds)
                .stream()
                .map(org -> OrganizationShortDto.builder()
                        .id(org.id())
                        .name(org.name())
                        .build())
                .collect(Collectors.toMap(OrganizationShortDto::id, Function.identity()));

        Set<Long> personIds = patients.stream()
                .map(Patient::getPersonId)
                .collect(Collectors.toSet());
        Map<Long, PersonShortDto> personShortDto = personFeignClient.getPersonShortDtos(personIds).stream()
                .collect(Collectors.toMap(PersonShortDto::personId, Function.identity()));

        List<OrganizationWithPatientShortDto> dtoList =
                patientMapper.toOrganizationWithPatientDtos(patients, organizationShortDto, personShortDto);
        return new GetCurrentUserPatientsResp(dtoList);
    }

    private GetCurrentUserPatientsResp emptyAnswer() {
        return new GetCurrentUserPatientsResp(Collections.emptyList());
    }
}
