package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealFullInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonWithStructureDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitPriceDateDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Visit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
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

    public GetAppealFullInfoForPatientResp getAppealFullInfoForPatientResp(List<PersonShortDto> people,
                                                                           List<PersonWithStructureDto> employees,
                                                                           List<VisitPriceDateDto> prices,
                                                                           Appeal appeal) {

        HashMap<Long, PersonShortDto> peopleMap = new HashMap<>();
        people.forEach(a -> peopleMap.put(a.personId(), a));
        HashMap<Long, PersonWithStructureDto> employeesMap = new HashMap<>();
        employees.forEach(e -> employeesMap.put(e.personId(), e));


        PatientShortDto patientShortDto = PatientShortDto.builder()
                .patientId(appeal.getPatient().getPersonId())
                .person(peopleMap.get(appeal.getPatient().getPersonId()))
                .build();

        DiseaseDepShortDto diseaseDepShortDto = DiseaseDepShortDto.builder()
                .diseaseDepId(appeal.getDiseaseDep().getId())
                .diseaseId(appeal.getDiseaseDep().getDisease().getDiseaseId())
                .name(appeal.getDiseaseDep().getDisease().getName())
                .identifier(appeal.getDiseaseDep().getDisease().getIdentifier())
                .build();



        List<VisitFullDto> visitFullDtoList = appeal.getVisits().stream()
                .map((Visit visit) -> {
                    PersonWithStructureDto employee = employeesMap.get(visit.getDoctor().getPersonId());
                    PersonShortDto personShortDto = peopleMap.get(visit.getDoctor().getPersonId());
                    return toVisitFullDto(visit, personShortDto, employee, prices);}
                )
                .sorted(Comparator.comparing(VisitFullDto::visitTime).reversed())
                .toList();


        return GetAppealFullInfoForPatientResp.builder()
                .appealId(appeal.getId())
                .appealStatus(appeal.getStatus())
                .patient(patientShortDto) //PatientShortDto  , нужен PersonShortDto
                .disease(diseaseDepShortDto) //DiseaseDepShortDto
                .visits(visitFullDtoList) //List<VisitFullDto>
                .build();
    }

    VisitFullDto toVisitFullDto(Visit visit, PersonShortDto personShortDto, PersonWithStructureDto employee, List<VisitPriceDateDto> prices) {
        //без деняк в услугах и без врачей

        List<MedicalServiceDepFullDto> medicalServicesDepDtoList = visit.getMedicalServicesDep().stream()
                .map(medicalServiceDep -> MedicalServiceDepFullDto
                        .builder()
                        .serviceDepId(medicalServiceDep.getId())
                        .serviceId(medicalServiceDep.getMedicalService().getMedicalServiceId())
                        .usableStatus(medicalServiceDep.getUsableStatus())
                        .name(medicalServiceDep.getMedicalService().getName())
                        .identifier(medicalServiceDep.getMedicalService().getIdentifier())
                        .money(findPrice(prices, visit, medicalServiceDep))
                        //.money(BigDecimal.valueOf(34343434l))
                        .build())
                .sorted(Comparator.comparing(MedicalServiceDepFullDto::money).reversed())
                .toList();

        DoctorShortDto doctorShortDto = DoctorShortDto.builder()
                .doctorId(personShortDto.personId())
                .position(PositionShortDto.builder()
                        .name(employee.structureName())
                        .id(employee.structureId())
                        .build()) //нужен лист позиций шорт дто
                .person(personShortDto)
                .build();


        return VisitFullDto.builder()
                .visitId(visit.getId())
                .visitTime(visit.getVisitTime())
                .doctor(doctorShortDto) //DoctorShortDto
                .medicalServicesDep(medicalServicesDepDtoList) // List<MedicalServiceDepFullDto> //
                .build();
    }

    BigDecimal findPrice(List<VisitPriceDateDto> prices, Visit visit, MedicalServiceDep msd) {
        BigDecimal result = null;
        result = BigDecimal.valueOf(222222222l);
        for (VisitPriceDateDto vpd : prices) {
            if ((vpd.visitId() == visit.getId()) &&
                    (vpd.visitDate().equals(LocalDate.from(visit.getVisitTime())))
                    && vpd.medicalService() == msd.getMedicalService().getMedicalServiceId()
                    && vpd.medicalOrg() == msd.getDepartment().getMedicalOrganization().getMedicalOrganizationId()
            ) result = vpd.price();
        }
        return result;
    }
}
