package academy.kata.mis.medicalservice.mapper;


import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.MedicalOrganization;
import academy.kata.mis.medicalservice.model.entity.Patient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PatientMapper {
    public List<OrganizationWithPatientShortDto> toOrganizationWithPatientDtos(
            List<Patient> patients,
            Map<Long, OrganizationShortDto> orgMap,
            Map<Long, PersonShortDto> personMap) {

        return patients.stream()
                .map(patient -> {
                    OrganizationShortDto orgDto = orgMap.get(patient.getMedicalOrganization().getMedicalOrganizationId());
                    PersonShortDto personDto = personMap.get(patient.getPersonId());
                    PatientShortDto patientDto = PatientShortDto.builder()
                            .patientId(patient.getPersonId())
                            .person(personDto)
                            .build();

                    return new OrganizationWithPatientShortDto(orgDto, patientDto);
                })
                .collect(Collectors.toList());
    }
}
