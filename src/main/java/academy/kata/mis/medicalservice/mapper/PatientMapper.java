package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealFullInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Visit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PatientMapper {

    public List<OrganizationWithPatientShortDto> toOrganizationWithPatientDtos(
            List<Patient> patients,
            Map<Long, OrganizationShortDto> organizationMap,
            Map<Long, PersonShortDto> personMap) {

        return patients.stream()
                .map(patient -> {
                    OrganizationShortDto organizationShortDto = organizationMap.get(patient.getMedicalOrganization().getMedicalOrganizationId());
                    PersonShortDto personDto = personMap.get(patient.getPersonId());
                    PatientShortDto patientDto = PatientShortDto.builder()
                            .patientId(patient.getPersonId())
                            .person(personDto)
                            .build();

                    return new OrganizationWithPatientShortDto(organizationShortDto, patientDto);
                })
                .collect(Collectors.toList());
    }

    public PatientShortDto toPatientShortDto(Patient patient, PersonShortDto person) {
        return new PatientShortDto(patient.getPersonId(), person);
    }

    public GetAppealFullInfoForPatientResp getAppealFullInfoForPatientResp(PersonShortDto personShortDto,
                                                                           List<Doctor> doctors,
                                                                           List<BigDecimal> prices,
                                                                           Appeal appeal) {

        PatientShortDto patientShortDto = PatientShortDto.builder()
                .patientId(appeal.getPatient().getPersonId())
                .person(personShortDto)
                .build();

        DiseaseDepShortDto diseaseDepShortDto = DiseaseDepShortDto.builder()
                .diseaseDepId(appeal.getDiseaseDep().getId())
                .diseaseId(appeal.getDiseaseDep().getDisease().getDiseaseId())
                .name(appeal.getDiseaseDep().getDisease().getName())
                .identifier(appeal.getDiseaseDep().getDisease().getIdentifier())
                .build();

        List<VisitFullDto> visitFullDtoList = appeal.getVisits().stream()
                .map(this::toVisitFullDto)
                .toList();


        return GetAppealFullInfoForPatientResp.builder()
                .appealId(appeal.getId())
                .appealStatus(appeal.getStatus())
                .patient(patientShortDto) //PatientShortDto  , нужен PersonShortDto
                .disease(diseaseDepShortDto) //DiseaseDepShortDto
                .visits(visitFullDtoList) //List<VisitFullDto>
                .build();
    }

    VisitFullDto toVisitFullDto(Visit visit) {
        //без деняк в услугах и без врачей

        List<MedicalServiceDepFullDto> medicalServicesDepDtoList = visit.getMedicalServicesDep().stream()
                .map(medicalServiceDep -> MedicalServiceDepFullDto
                        .builder()
                        .serviceDepId(medicalServiceDep.getId())
                        .serviceId(medicalServiceDep.getMedicalService().getMedicalServiceId())
                        .usableStatus(medicalServiceDep.getUsableStatus())
                        .name(medicalServiceDep.getMedicalService().getName())
                        .identifier(medicalServiceDep.getMedicalService().getIdentifier())
                        .money(null)
                        .build())
                .toList();


        return VisitFullDto.builder()
                .visitId(visit.getId())
                .visitTime(visit.getVisitTime())
                .doctor(null) //DoctorShortDto
                .medicalServicesDep(medicalServicesDepDtoList) // List<MedicalServiceDepFullDto> //
                .build();
    }
}
