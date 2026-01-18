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
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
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

        if (employees == null) employees = new ArrayList<>();
        if (people == null) {
            log.warn("patient information not found in personService");
            throw new NotFoundException("Вы не добавлены в базу данных, свяжитесь со службой поддержки");
        }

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
                .patient(patientShortDto)
                .disease(diseaseDepShortDto)
                .visits(visitFullDtoList)
                .build();
    }

    VisitFullDto toVisitFullDto(Visit visit, PersonShortDto personShortDto, PersonWithStructureDto employee, List<VisitPriceDateDto> prices) {

        if (personShortDto == null) {
            log.warn("person not found in PersonService");
            throw new NotFoundException("Личность не найдена в базе личностей, пожалуйста обратитесь к администратору.");
        }
        if (employee == null) {
            log.warn("employee not found in EmployeeService");
            throw new NotFoundException("Сотрудник не найден в базе, за дополнительными сведениями пожалуйста обратитесь к администратору.");
        }

        List<MedicalServiceDepFullDto> medicalServicesDepDtoList = visit.getMedicalServicesDep().stream()
                .map(medicalServiceDep -> {
                    BigDecimal price = findPrice(prices, visit, medicalServiceDep);
                    if (price == null) {
                        log.warn("price not found in EconomicService");
                        throw new NotFoundException("Невозможно определить цену, пожалуйста обратитесь к администратору.");
                    }
                    return MedicalServiceDepFullDto
                            .builder()
                            .serviceDepId(medicalServiceDep.getId())
                            .serviceId(medicalServiceDep.getMedicalService().getMedicalServiceId())
                            .usableStatus(medicalServiceDep.getUsableStatus())
                            .name(medicalServiceDep.getMedicalService().getName())
                            .identifier(medicalServiceDep.getMedicalService().getIdentifier())
                            .money(price)
                            .build();
                })
                .sorted(Comparator.comparing(MedicalServiceDepFullDto::money).reversed())
                .toList();

        DoctorShortDto doctorShortDto = DoctorShortDto.builder()
                .doctorId(visit.getDoctor().getEmployeeId())
                .position(PositionShortDto.builder()
                        .name(employee.structureName())
                        .id(employee.structureId())
                        .build())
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

        for (VisitPriceDateDto vpd : prices) {
            if ((Objects.equals(vpd.visitId(), visit.getId()))
                    && (vpd.visitDate().equals(LocalDate.from(visit.getVisitTime())))
                    && vpd.medicalService().equals(msd.getMedicalService().getMedicalServiceId())
                    && vpd.medicalOrg().equals(msd.getDepartment().getMedicalOrganization().getMedicalOrganizationId())
            ) {
                result = vpd.price();
                break;
            }
        }
        return result;
    }
}
