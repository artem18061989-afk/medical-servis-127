package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorInformationDto;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorsTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
import academy.kata.mis.medicalservice.dto.contract.patient.SignUpForTalonResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.DailyFreeTalonsDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonFullDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.PatientMapper;
import academy.kata.mis.medicalservice.mapper.TalonMapper;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ordering.DateOrder;
import academy.kata.mis.medicalservice.model.exception.BadRequestException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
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
    private final TalonService talonService;
    private final TalonMapper talonMapper;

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

    @Override
    public GetDoctorsTalonsResp getDoctorsTalons(Long patientId,
                                                 Long doctorId,
                                                 LocalDateTime dateStart,
                                                 LocalDateTime dateEnd,
                                                 int page,
                                                 int count,
                                                 DateOrder order) {

        // 1. Получение свободных талонов (все проверки уже выполнены в контроллере)
        Set<Talon> doctorTalons = talonService.findFreeTalonsByDoctorIdAndDateRange(
                doctorId, dateStart, dateEnd);

        if (doctorTalons.isEmpty()) {
            log.info("У доктора {} нет свободных талонов в диапазоне {} — {}",
                    doctorId, dateStart, dateEnd);
            return emptyAnswerForDoctorsTalonsResp();
        }

        // 2. Группировка талонов по дням
        List<DailyFreeTalonsDto> dailyTalons = talonMapper.groupTalonsByDay(new ArrayList<>(doctorTalons));

        // 3. Сортировка по дате
        Comparator<DailyFreeTalonsDto> comparator = Comparator.comparing(DailyFreeTalonsDto::date);
        if (order == DateOrder.DESC) {
            comparator = comparator.reversed();
        }
        dailyTalons.sort(comparator);

        // 4. Пагинация по дням
        List<DailyFreeTalonsDto> pagedTalons = paginate(dailyTalons, page, count);

        // 5. Финальный ответ
        return new GetDoctorsTalonsResp(dailyTalons.size(), pagedTalons);
    }

    @Override
    public SignUpForTalonResp getSignUpForTalon(long patientId, long talonId) {
        // 1. Получаем основные сущности из БД
        Patient patient = patientService.findPatientByPersonId(patientId)
                .orElseThrow(() -> new NotFoundException("Пациент с ID " + patientId + " не найден."));

        Talon talon = talonService.findTalonById(talonId)
                .orElseThrow(() -> new NotFoundException("Талон с ID " + talonId + " не найден."));

        Doctor doctor = talon.getDoctor();
        Department department = doctor.getDepartment();

        // 2. Бизнес-логика: проверка, что у пациента нет другой записи в это же отделение
        boolean hasExistingTalon = talonService.findTalonsByPatientId(patientId)
                .stream()
                .filter(t -> t.getDatetime().isAfter(LocalDateTime.now()))
                .filter(t -> t.getDoctor() != null && t.getDoctor().getDepartment() != null)
                .anyMatch(t -> Objects.equals(
                        t.getDoctor().getDepartment().getDepartmentId(),
                        department.getDepartmentId()
                ));

        if (hasExistingTalon) {
            log.warn("У пациента {} уже есть активный талон в департамент {}", patientId, department.getDepartmentId());
            throw new BadRequestException("У вас уже есть активная запись к врачу в этом отделении.");
        }

        // 3. Обновляем информацию о талоне
        talon.setPatient(patient);
        log.info("Сохраняем талон с ID: {}", talon.getId());
        talonService.saveTalon(talon);
        log.info("id и пациент {} {}", talon.getId(), talon.getPatient());

        // 4. Получаем данные из других микросервисов (оставляем оптимизацию с одним вызовом)
        GetDoctorInformationDto doctorInfo = structureFeignClient.getDoctorInfo(doctor.getEmployeeId());

        // Агрегируем DTO
        PersonShortDto patientPersonDto = personFeignClient.getPersonShortDto(patientId);
        PatientShortDto patientShortDto = new PatientShortDto(patientId, patientPersonDto);

        OrganizationDto organizationDto = structureFeignClient.getOrganizationById(
                department.getMedicalOrganization().getMedicalOrganizationId()
        );

        PersonShortDto doctorPersonDto = personFeignClient.getPersonShortDto(doctor.getPersonId());
        DoctorDto doctorDto = new DoctorDto(
                doctor.getEmployeeId(),
                doctorPersonDto,
                doctorInfo.positionShortDto(),
                doctorInfo.cabinetShortDto()
        );

        DepartmentDto departmentDto = structureFeignClient.getDepartmentDtoById(department.getDepartmentId());

        // 5. Маппинг в финальный DTO и возврат результата
        TalonFullDto talonDto = talonMapper.toFullDto(talon, departmentDto, organizationDto, doctorDto, patientShortDto);
        return new SignUpForTalonResp(talonDto);
    }

    private List<DailyFreeTalonsDto> paginate(List<DailyFreeTalonsDto> list, int page, int count) {
        int fromIndex = Math.max((page - 1) * count, 0);
        if (fromIndex >= list.size()) return List.of();
        int toIndex = Math.min(fromIndex + count, list.size());
        return list.subList(fromIndex, toIndex);
    }

    private GetDoctorsTalonsResp emptyAnswerForDoctorsTalonsResp() {
        return new GetDoctorsTalonsResp(
                0, Collections.emptyList());
    }

    private GetCurrentUserPatientsResp emptyAnswer() {
        return new GetCurrentUserPatientsResp(Collections.emptyList());
    }


}
