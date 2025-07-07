package academy.kata.mis.medicalservice.service.impl;


import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.PatientMapper;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientBusinessServiceImpl implements PatientBusinessService {
    private final PatientService patientService;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final PatientMapper patientMapper;

    @Override
    public GetCurrentUserPatientsResp getCurrentUserPatient(UUID userId) {
        List<Patient> patients = patientService.findAllByUserIdWithOrganizationAndPerson(userId);
        if (patients.isEmpty()) {
            return emptyAnswer();
        }

        // Получаем организации
        Set<Long> orgIds = patients.stream()
                .map(p -> p.getMedicalOrganization().getMedicalOrganizationId())
                .collect(Collectors.toSet());

        Map<Long, OrganizationShortDto> orgMap = orgIds.stream()
                .map(id -> {
                    var fullOrg = structureFeignClient.getOrganizationById(id);
                    return OrganizationShortDto.builder()
                            .id(fullOrg.id())
                            .name(fullOrg.name())
                            .build();
                })
                .collect(Collectors.toMap(OrganizationShortDto::id, Function.identity()));

        // Получаем персоны
        Map<Long, PersonShortDto> personMap = patients.stream()
                .map(Patient::getPersonId)
                .distinct()
                .collect(Collectors.toMap(
                        Function.identity(),
                        personFeignClient::getPersonShortDto
                ));

        // Передаем все данные в маппер
        List<OrganizationWithPatientShortDto> dtoList = patientMapper.toOrganizationWithPatientDtos(patients, orgMap, personMap);

        return new GetCurrentUserPatientsResp(dtoList);
    }

    private GetCurrentUserPatientsResp emptyAnswer() {
        return new GetCurrentUserPatientsResp(Collections.emptyList());
    }
}
