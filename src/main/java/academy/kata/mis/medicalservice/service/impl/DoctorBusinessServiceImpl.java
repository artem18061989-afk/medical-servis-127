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
import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;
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
import academy.kata.mis.medicalservice.model.exception.ParamException;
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
    private int doctorTalonVisibilityDays;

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
        long doctorId = doctor.getEmployeeId();
        LocalDateTime startingDataOnPage = dateStart.plusDays((long) size * (page - 1) - 1);
        LocalDateTime endingDataOnPage = dateEnd.plusDays(size + 1);
        if (!endingDataOnPage.isAfter(dateEnd.plusDays(doctorTalonVisibilityDays)))
            log.debug("Видимость страницы в пределах {}  дней", doctorTalonVisibilityDays);
        else {
            throw new TalonNotFoundException(String.format("Видимость страницы в пределах {} дней" + doctorTalonVisibilityDays));
        }
        List<Talon> talons = talonService.findTalonsByDoctorWithDateAndSort(doctorId, startingDataOnPage, endingDataOnPage, talonsOrder);
        List<DayWithDoctorsDto> dayWithDoctorsDtos = new ArrayList<>();
        Comparator<LocalDate> comparator = switch (daysOrder) {
            case DATETIME_ASC -> Comparator.naturalOrder();
            case DATETIME_DESC -> Comparator.reverseOrder();
        };
        Map<LocalDate, List<Talon>> daysTalonsMap = talons.stream().collect(
                Collectors.groupingBy(talon -> talon.getDatetime().toLocalDate(),
                        () -> new TreeMap<>(comparator),
                        Collectors.toList())
        );
        if (daysTalonsMap.isEmpty()) {
            log.debug("На странице нет талонов");
        }
        for (Map.Entry<LocalDate, List<Talon>> entry : daysTalonsMap.entrySet()) {
            LocalDate localDate = entry.getKey();
            List<Talon> talonList = entry.getValue();
            DoctorShortDto doctorShortDto = DoctorShortDto.builder()
                    .doctorId(doctorId)
                    .person(personFeignClient.getPersonShortDto(doctor.getPersonId()))
                    .position(structureFeignClient.findPositionShortDtoByEmployeeId(doctorId))
                    .build();
            List<TalonShortDto> talonShortDtos = new ArrayList<>();
            for (Talon talon : talonList) {
                if (talon == null) {
                    log.error("Талонов нет");
                    throw new ParamException("Талонов нет");
                }
                boolean assigned = talon.getPatient() != null && talon.getDoctor() != null;
                TalonShortDto talonShortDto = TalonShortDto.builder()
                        .id(talon.getId())
                        .time(talon.getDatetime().toLocalTime())
                        .isAssigned(assigned)
                        .build();
                talonShortDtos.add(talonShortDto);
            }
            List<DoctorWithTalonsShortDto> doctorWithTalonsShortDtos = new ArrayList<>();
            DoctorWithTalonsShortDto doctorWithTalonsShortDto = DoctorWithTalonsShortDto.builder()
                    .doctor(doctorShortDto)
                    .talons(talonShortDtos)
                    .build();
            doctorWithTalonsShortDtos.add(doctorWithTalonsShortDto);
            DayWithDoctorsDto dayWithDoctorsDto = DayWithDoctorsDto.builder()
                    .date(localDate)
                    .doctors(doctorWithTalonsShortDtos)
                    .build();
            dayWithDoctorsDtos.add(dayWithDoctorsDto);
        }
        return new GetDoctorTalonsByParamResp(daysTalonsMap.size(), dayWithDoctorsDtos);
    }

    @Override
// Получить список обычных докторов по департаменту (без заведующих/директоров)
    public List<DoctorIdentityDto> getDoctorIdentitiesByDepartment(Long departmentId) {
        log.debug("[getDoctorIdentitiesByDepartment] deptId={}", departmentId);

        List<Doctor> doctors = getDoctorsByDepartment(departmentId);
        if (doctors.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> employeeIds = doctors.stream()
                .map(Doctor::getEmployeeId)
                .collect(Collectors.toSet());
        log.debug("Собрано employeeIds: {}", employeeIds);

        Map<Long, String> employeeStatuses = getEmployeeStatuses(employeeIds);
        Map<Long, String> positions = getEmployeePositions(employeeIds);

        List<DoctorIdentityDto> result = doctors.stream()
                .filter(doc -> EmployeeStatus.WORK.name().equals(employeeStatuses.get(doc.getEmployeeId())))
                .filter(doc -> isRegularDoctor(doc.getEmployeeId(), positions))
                .map(doc -> doctorMapper.toDoctorIdentityDto(
                        doc,
                        EmployeeStatus.valueOf(employeeStatuses.get(doc.getEmployeeId())),
                        positions.get(doc.getEmployeeId())
                ))
                .toList();

        log.debug("Итого врачей (DOCTOR) для департамента {}: {}", departmentId, result.size());
        return result;
    }

    // Найти всех докторов по департаменту
    private List<Doctor> getDoctorsByDepartment(Long departmentId) {
        List<Doctor> doctors = doctorService.findAllByDepartmentId(departmentId);
        log.debug("Найдено {} докторов в департаменте {}", doctors.size(), departmentId);
        return doctors;
    }

    // Подтянуть статусы сотрудников по их ID
    private Map<Long, String> getEmployeeStatuses(Set<Long> employeeIds) {
        Map<Long, String> statuses = structureFeignClient.getEmployeeStatusByEmployeeIds(employeeIds).stream()
                .collect(Collectors.toMap(GetEmployeeStatusDto::employeeId, GetEmployeeStatusDto::status));
        log.debug("Подтянуты статусы: {}", statuses);
        return statuses;
    }

    // Подтянуть должности сотрудников по их ID
    private Map<Long, String> getEmployeePositions(Set<Long> employeeIds) {
        Map<Long, String> positions = structureFeignClient.getDoctorsPositionsByEmployeeId(employeeIds).stream()
                .collect(Collectors.toMap(GetPositionByEmployeeIds::employeeId,
                        p -> p.positionShortDto().name()));
        log.debug("Подтянуты должности: {}", positions);
        return positions;
    }

    // Проверить, что сотрудник — обычный DOCTOR (не CHIEF, не DIRECTOR)
    private boolean isRegularDoctor(Long employeeId, Map<Long, String> positions) {
        String posName = positions.get(employeeId);
        if (posName == null) return false;
        String[] parts = posName.toUpperCase(Locale.ROOT).split("\\s+");
        boolean isDoctor = Arrays.asList(parts).contains("DOCTOR");

        if (!isDoctor) {
            log.debug("Исключён employeeId={}, должность={}", employeeId, posName);
        }
        return isDoctor;
    }
}
