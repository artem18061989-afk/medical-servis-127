package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.*;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortDto;
import academy.kata.mis.medicalservice.dto.entity.building.BuildingShortDto;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.day.DayWithDoctorsDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithTalonsShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithDoctorsShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.dto.feign.GetOrganizationNamesWithIds;
import academy.kata.mis.medicalservice.dto.feign.GetPositionByEmployeeIds;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.DoctorAppealMapper;
import academy.kata.mis.medicalservice.mapper.DoctorMapper;
import academy.kata.mis.medicalservice.mapper.TalonMapper;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;
import academy.kata.mis.medicalservice.model.exception.BadParamException;
import academy.kata.mis.medicalservice.model.exception.TalonNotFoundException;
import academy.kata.mis.medicalservice.service.AppealService;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorBusinessServiceImpl implements DoctorBusinessService {
    private final DoctorService doctorService;
    private final AppealService appealService;
    private final PersonFeignClient personFeignClient;
    private final StructureFeignClient structureFeignClient;
    private final DoctorMapper doctorMapper;
    private final TalonService talonService;
    private final TalonMapper talonMapper;
    private final DoctorAppealMapper doctorAppealMapper;

    @Value("${doctor.talon.visibility.days}")
    private  int doctorTalonVisibilityDays;

    @Override
    public GetCurrentUserDoctorsResp getCurrentUserDoctors(UUID userId) {
        List<Doctor> doctors = doctorService.findAllByUserIdWithDepAndMed(userId);
        if (doctors.isEmpty()) {
            return emptyAnswer();
        }
        Set<Long> employeeIds = doctors.stream()
                .map(Doctor::getEmployeeId)
                .collect(Collectors.toSet());
        Map<Long, String> employeeStatuses = structureFeignClient.getEmployeeStatusByEmployeeIds(employeeIds).stream()
                .collect(Collectors.toMap(GetEmployeeStatusDto::employeeId, GetEmployeeStatusDto::status));
        List<Doctor> workingDoctors = getWorkingDoctors(doctors, employeeStatuses);
        if (workingDoctors.isEmpty()) {
            return emptyAnswer();
        }
        Set<Long> organizationIds = workingDoctors.stream()
                .map(doctor -> doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId())
                .collect(Collectors.toSet());
        Set<Long> departmentIds = workingDoctors.stream()
                .map(doctor -> doctor.getDepartment().getDepartmentId())
                .collect(Collectors.toSet());
        GetOrganizationNamesWithIds organizationNamesWithIds = new GetOrganizationNamesWithIds(
                organizationIds.stream()
                        .map(orgId -> new OrganizationShortDto(
                                orgId, structureFeignClient.getOrganizationById(orgId).name()))
                        .toList());
        GetDepartmentNamesByIds departmentNames = structureFeignClient.getDepartmentNamesByIds(departmentIds);
        List<GetPositionByEmployeeIds> positionsList = structureFeignClient.getDoctorsPositionsByEmployeeId(employeeIds);
        Map<Long, PositionShortDto> positions = positionsList.stream()
                .collect(Collectors.toMap(GetPositionByEmployeeIds::employeeId, GetPositionByEmployeeIds::positionShortDto));
        Map<Long, Map<Long, List<Doctor>>> groupedDoctors = groupingDoctorsByOrgAndDept(workingDoctors);

        List<OrganizationWithDoctorsShortDto> organizationDtos = doctorMapper.buildOrganizationDtos(
                groupedDoctors,
                organizationNamesWithIds,
                departmentNames.departmentNames(),
                positions
        );
        return new GetCurrentUserDoctorsResp(organizationDtos);
    }

    private GetCurrentUserDoctorsResp emptyAnswer() {
        return new GetCurrentUserDoctorsResp(Collections.emptyList());
    }

    private Map<Long, Map<Long, List<Doctor>>> groupingDoctorsByOrgAndDept(List<Doctor> doctors) {
        return doctors.stream()
                .collect(Collectors.groupingBy(
                        doctor -> doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                        Collectors.groupingBy(doctor -> doctor.getDepartment().getDepartmentId())
                ));
    }

    private List<Doctor> getWorkingDoctors(List<Doctor> doctors, Map<Long, String> employeeStatuses) {
        return doctors.stream()
                .filter(doctor -> EmployeeStatus.WORK.name().equals(employeeStatuses.get(doctor.getEmployeeId())))
                .toList();
    }

    @Override
    public GetCurrentDoctorInfoResp getCurrentDoctorInfo(Long employeeId) {
        PersonShortDto personShortDto = personFeignClient.getPersonShortDto(employeeId);
        GetDoctorInformationDto getDoctorInformationDto = structureFeignClient.getDoctorInfo(employeeId);
        PositionShortDto positionShortDto = getDoctorInformationDto.positionShortDto();
        OrganizationDto organizationDto = getDoctorInformationDto.organizationDto();
        BuildingShortDto buildingShortDto = getDoctorInformationDto.buildingShortDto();
        CabinetShortDto cabinetShortDto = getDoctorInformationDto.cabinetShortDto();

        return new GetCurrentDoctorInfoResp(employeeId, personShortDto, positionShortDto, organizationDto, buildingShortDto, cabinetShortDto);
    }

    @Override
    public GetDoctorCurrentDayTalonsResp getDoctorCurrentDayTalonsResp(Doctor doctor,
                                                                       LocalDate now,
                                                                       PositionShortDto positionShort) {
        long doctorPersonId = doctor.getPersonId();
        log.debug("[getPersonShortDto method] with person id: {}", doctorPersonId);
        PersonShortDto personShortDto = personFeignClient.getPersonShortDto(doctorPersonId);
        Set<Talon> talons = talonService.findTalonsByDoctorIdAndDate(doctor.getEmployeeId(), now);
        DoctorWithTalonsShortDto doctorWithTalonsShortDto = doctorMapper.createDoctorWithTalonsShort(
                doctor,
                talonMapper.getTalonsShort(talons),
                positionShort,
                personShortDto);
        return GetDoctorCurrentDayTalonsResp.builder()
                .day(DayWithDoctorsDto.builder()
                        .date(now)
                        .doctors(Collections.singletonList(doctorWithTalonsShortDto))
                        .build())
                .build();
    }

    @Override
    public GetAppealsByPatientResp getAppealsByPatient(Long patientId,
                                                       AppealStatus status,
                                                       int page,
                                                       int size) {
        log.debug("Fetching appeals for patientId={}, status={}, page={}, size={}",
                patientId, status, page, size);
        Page<Appeal> appealsPage = appealService.findByPatientPersonIdAndStatus(
                patientId,
                status,
                PageRequest.of(page - 1, size));

        List<AppealShortDto> appealDtos = appealsPage.getContent().stream()
                .map(doctorAppealMapper::getAppealShortDto)
                .collect(Collectors.toList());

        return new GetAppealsByPatientResp(appealsPage.getTotalElements(), appealDtos);
    }


    @Override
    public GetDoctorTalonsByParamResp getDoctorTalonsByParamResp(Doctor doctor,
                                                                 int size,
                                                                 int page,
                                                                 LocalDateTime dateStart,
                                                                 LocalDateTime dateEnd,
                                                                 TalonOrder daysOrder,
                                                                 TalonOrder talonsOrder) {
        Long doctorId = doctor.getEmployeeId();
        LocalDateTime startingDataOnPage = dateStart.plusDays(size * (page - 1) - 1);
        LocalDateTime endingDataOnPage = dateEnd.plusDays(size + 1);
        if (endingDataOnPage.isAfter(startingDataOnPage.plusDays(doctorTalonVisibilityDays))) {
            throw new BadParamException("Видимость страницы в пределах 14 дней" );
        }
        List <Talon> talons = talonService.findTalonsByDoctorWithDateAndSort(doctorId,startingDataOnPage,endingDataOnPage,talonsOrder);

        Comparator <LocalDate> comporator = switch (daysOrder) {
            case DATETIME_ASC -> Comparator.naturalOrder();
            case DATETIME_DESC -> Comparator.reverseOrder();
        };
        Map<LocalDate, List<Talon>> daysTalonsMap = talons.stream().collect(
               Collectors.groupingBy(talon -> talon.getDatetime().toLocalDate(),
                       ()-> new TreeMap<>(comporator),
                               Collectors.toList())

        );
        if (daysTalonsMap.isEmpty()) {
            throw new TalonNotFoundException("На странице нет талонов");

        }
        List<DayWithDoctorsDto> dayWithDoctorsDtos = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Talon>> entry : daysTalonsMap.entrySet()) {
            LocalDate localDate = entry.getKey();
            List<Talon> talonList = entry.getValue();
            DoctorShortDto doctorShortDto = DoctorShortDto.builder()
                    .doctorId(doctorId)
                    .person(personFeignClient.getPersonShortDto(doctorId))
                    .position(structureFeignClient.
                    .build();

        }
        return null;
    }
}