package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorsTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDoctorInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDoctorsResp;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.MedicalOrganization;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DateOrder;
import academy.kata.mis.medicalservice.model.exception.BadRequestException;
import academy.kata.mis.medicalservice.model.exception.EmployeeStatusException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@PreAuthorize("hasAuthority('PATIENT')")
@Slf4j
@RestController
@RequestMapping("/api/medical/patient/doctor")
@RequiredArgsConstructor
public class PatientDoctorController {
    @Value("${patient.talon.visibility.days}")
    private int visibilityDaysForPatient;
    @Value("${spring.application.name}")
    private String appName;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final PatientBusinessService patientBusinessService;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final StructureFeignClient structureFeignClient;

    /*
    пациент получает докторов отделения с талонами

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является пациентом
     - отделение существует
     - пациент и отделение из одной организации
     - переданные даты в хронологическом порядке
    параметры:
     - dateStart - начало поиска. если не передан использовать сейчас
     - dateEnd - конец поиска. если не передан использовать максимальную область видимости талонов пациентом
     - departmentId - если не передан то искать во всех отделениях учреждения пациента
     - order - направление сортировки по дате
    необходимо:
     - создать параметр в проперти если нету - область видимости талонов пациентом и задать значение 14
     - вернуть всех врачей у которых есть свободные талоны в переданный период
     */
    public GetDoctorsResp getDoctors(Long patientId,
                                     Long departmentId,
                                     DateOrder order,
                                     LocalDateTime dateStart,
                                     LocalDateTime dateEnd) {
        return null;
    }


    /* todo Кутманбек Рыскулов
    пациент полчает свободные талоны доктора в временном диапазоне, с пагинацией, с сортировкой

    необходмо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
     - доктор существует
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     - пациент и доктор из одной организации
     - переданные даты в хронологическом порядке
    параметры:
     - dateStart - дата начала поиска. если не передана - использвать сейчас
     - dateEnd - дата конца поиска. если не передана - использовать сейчас + область видимости талонов пацентом
     - count - количество дней на странице (по умолчанию 3)
     - page - номер страницы (по умолчанию 1)
     - order - направление сортировки по дате
    необходимо:
     - создать параметр в проперти если нету - область видимости талонов пациентом и задать значение 14 в локал ямл
     - вернуть свободные талоны доктора сгруппированные по дням с пагинацией
     */
    @GetMapping("/talons/by/date")
    @Operation(
            summary = "Получить свободные талоны врача",
            description = """
                    Авторизованный пользователь (пациент) получает свободные талоны доктора
                    во временном диапазоне с пагинацией и сортировкой по дате.
                    
                    Условия:
                    - Пациент и доктор должны существовать
                    - Авторизованный пользователь должен быть этим пациентом
                    - Пациент и доктор из одной организации
                    - Доктор должен иметь статус EmployeeStatus.WORK
                    - Даты должны быть в хронологическом порядке
                    """
    )
    public GetDoctorsTalonsResp getDoctorsTalons(
            @RequestParam Long patientId,
            @RequestParam Long doctorId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateStart,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateEnd,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "3") int count,
            @RequestParam(defaultValue = "ASC") DateOrder order,
            Principal principal
    ) {
        UUID userId = UUID.fromString(principal.getName());
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start = dateStart != null ? dateStart : now;
        LocalDateTime end = dateEnd != null ? dateEnd : now.plusDays(visibilityDaysForPatient);

        log.debug("[getDoctorsTalons] userId={}, patientId={}, doctorId={}, start={}, end={}, page={}, count={}, order={}",
                userId, patientId, doctorId, start, end, page, count, order);

        // 1. Проверка корректности диапазона дат
        if (start.isAfter(end)) {
            log.warn("[getDoctorsTalons] Некорректный диапазон дат: start={} > end={}", start, end);
            throw new BadRequestException("Некорректный диапазон дат");
        }

        // 2. Валидация пациента и проверка авторизации
        Optional<Patient> patientOpt = patientService.findPatientById(patientId);
        if (patientOpt.isEmpty()) {
            log.warn("Пациент с ID {} не найден", patientId);
            throw new NotFoundException("Пациент с id " + patientId + " не найден");
        }

        if (!userId.equals(patientOpt.get().getUserId())) {
            log.warn("Доступ запрещен: user {} пытается получить талоны пациента {}", patientOpt.get().getPersonId(), patientId);
            throw new EmployeeStatusException("Пользователь не имеет доступа к данным пациента");
        }

        // 3. Валидация доктора
        Optional<Doctor> doctorOpt = Optional.ofNullable(doctorService.findDoctorById(doctorId));
        if (doctorOpt.isEmpty()) {
            log.warn("Доктор с ID {} не найден", doctorId);
            throw new NotFoundException("Доктор с ID " + doctorId + " не найден");
        }

        // 4. Проверка статуса доктора
        GetEmployeeStatusDto doctorStatus = structureFeignClient.getEmployeeStatusByEmployeeId(doctorId);
        if (!EmployeeStatus.WORK.name().equals(doctorStatus.status())) {
            log.info("Доктор {} не работает (статус = {})", doctorId, doctorStatus.status());
            throw new BadRequestException("Статус доктора: " + doctorStatus.status());
        }

        // 5. Проверка, что доктор и пациент из одной организации
        Long patientOrgId = Optional.ofNullable(patientOpt.get().getMedicalOrganization())
                .map(MedicalOrganization::getMedicalOrganizationId)
                .orElse(null);

        Long doctorOrgId = Optional.ofNullable(doctorOpt.get().getDepartment())
                .map(Department::getMedicalOrganization)
                .map(MedicalOrganization::getMedicalOrganizationId)
                .orElse(null);

        if (patientOrgId == null || !patientOrgId.equals(doctorOrgId)) {
            log.warn("Организации пациента {} и доктора {} не совпадают", patientId, doctorId);
            throw new BadRequestException("Доктор и пациент находятся в разных организациях");
        }

        // 6. Получение ответа от бизнес-слоя
        GetDoctorsTalonsResp response = patientBusinessService.getDoctorsTalons(
                patientId, doctorId, start, end, page, count, order
        );

        log.debug("[getDoctorsTalons] response totalDays={}, talonDaysCount={}",
                response.totalCount(), response.days().size());

        if (!response.days().isEmpty()) {
            try {
                kafkaAuditMessageClient.sendMessage(
                        kafkaAuditMessageClient.createAuditMessageDto(
                                patientOrgId,
                                EventType.MANUAL,
                                UUID.randomUUID().toString(),
                                appName,
                                "Пациент запросил свободные талоны врача",
                                userId.toString(),
                                response.toString(),
                                Status.SUCCESS
                        )
                );
            } catch (Exception e) {
                log.error("[getDoctorsTalons] Ошибка при отправке в Kafka: {}", e.getMessage());
            }
        } else {
            log.warn("[getDoctorsTalons] userId={} — не найдено свободных талонов", userId);
            throw new NotFoundException("не найдено свободных талонов");
        }
        // 7. Финальный ответ
        return response;
    }

    /*
    пациент получает информацию по доктору

    необходмо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
     - доктор существует
     - пациент и доктор из одной организации
     */
    public GetDoctorInfoForPatientResp getDoctorInfoForPatient(long patientId,
                                                               long doctorId) {
        return null;
    }
}