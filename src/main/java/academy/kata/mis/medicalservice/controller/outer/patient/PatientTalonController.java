package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.emailmessageclient.model.enums.MessageType;
import academy.kata.mis.medicalservice.dto.contract.notification.SignUpTalonNotificationDto;
import academy.kata.mis.medicalservice.dto.contract.patient.CancelReservationResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAssignedTalonsByPatientResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetPatientTalonFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.SignUpForTalonResp;
import academy.kata.mis.medicalservice.kafka.service.KafkaStringEmailMessageService;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ContractName;
import academy.kata.mis.medicalservice.model.exception.BadRequestException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import academy.kata.mis.medicalservice.service.TalonService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient/talon")
@RequiredArgsConstructor
@Slf4j
public class PatientTalonController {
    private final PatientService patientService;
    private final PatientBusinessService patientBusinessService;
    private final TalonService talonService;
    private final DoctorService doctorService;
    @Value("${patient.talon.visibility.minutes-before-appointment:30}")
    private int minutesBeforeAppointment;
    private final KafkaStringEmailMessageService emailMessageService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    @Value("${spring.application.name}")
    private String appName;

    public GetAssignedTalonsByPatientResp getAssignedTalonsByPatient(Long patientId) {
        Patient patient = patientService.findPatientById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found"));

        // Этап 1: не запрашиваем данные из внешних микросервисов,
        // возвращаем минимальный результат (пока null, как в задании).
        return null;
    }

    public GetPatientTalonFullInfoResp getPatientTalonFullInfo(Long patientId,
                                                               Long talonId) {
        Patient patient = patientService.findPatientById(patientId)
                .orElseThrow(() -> new NotFoundException("Patient not found"));

        Talon talon = talonService.findTalonWithDoctorAndDepartmentById(talonId)
                .orElseThrow(() -> new NotFoundException("Talon not found"));

        if (talon.getPatient() == null || !Objects.equals(talon.getPatient().getPersonId(), patientId)) {
            log.warn("Талон {} не принадлежит пациенту {}", talonId, patientId);
            throw new BadRequestException("Талон не занят указанным пациентом");
        }

        // Отправляем простое сообщение в аудит (без дополнительных данных внешних сервисов)
        try {
            Long orgId = null;
            if (talon.getDoctor() != null &&
                    talon.getDoctor().getDepartment() != null &&
                    talon.getDoctor().getDepartment().getMedicalOrganization() != null) {
                orgId = talon.getDoctor().getDepartment().getMedicalOrganization().getMedicalOrganizationId();
            }

            kafkaAuditMessageClient.sendMessage(
                    kafkaAuditMessageClient.createAuditMessageDto(
                            orgId,
                            EventType.MANUAL,
                            UUID.randomUUID().toString(),
                            appName,
                            "Пациент получил информацию по талону",
                            patient.getUserId() != null ? patient.getUserId().toString() : null,
                            talonId != null ? talonId.toString() : null,
                            Status.SUCCESS
                    )
            );
        } catch (Exception e) {
            log.warn("Ошибка при отправке события в аудит: {}", e.getMessage());
        }

        // Этап 1: пока возвращаем null (данные из других микросервисов не подтягиваем)
        return null;
    }

    /* todo Дольский Николай
     пациент отменяет запись на прием к врачу

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
      - талон существует
      - талон занят пациентом
     необходимо:
      - снять запись с приема
      - талон должен остаться без пациента
      - отправить пациенту информацию что запись анулирована по инициативе пациента (телеграмм и мейл)
      - отправить событие в аудит
     */
    public CancelReservationResp cancelReservation(long patientId,
                                                   long talonId) {
        return null;
    }

    /*
    пациент записывается на прием к доктору

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является пациентом
     - талон существует
     - талон не занят никаким пациентом
     - талон и пациент из одной организации
     - до начала действия талона более (параметр из проперти) минут
     - у пациента не должно быть действующих записей в текущее отделение
     - пациент и доктор не могут являться одним и тем же пользователем
    необходимо:
     - создать парамет проперти если нету - время до начала приема разрешенное к записи для пациента
     - записать пациента на прием к врачу
     - отправить пациенту информацию о том что он записался на прием к врачу (телеграмм и мейл)
     - отправить запись в аудит
    */
    @PostMapping("/sign/up")
    @Operation(summary = "Записаться на приём к доктору",
            description = "Авторизованный пользователь записывается на приём к врачу своей медорганизации")
    public SignUpForTalonResp signUpForTalon(@RequestParam long patientId,
                                             @RequestParam long talonId,
                                             Principal principal) {

        UUID userId = UUID.fromString(principal.getName());

        Patient patient = patientService.findPatientByPersonId(patientId)
                .orElseThrow(() -> {
                    log.warn("Пациент с ID {} не найден", patientId);
                    return new NotFoundException("Пациент с id " + patientId + " не найден");
                });

        if (!userId.equals(patient.getUserId())) {
            log.warn("Пользователь {} не имеет доступа к пациенту {}", userId, patientId);
            throw new BadRequestException("Нет доступа к данным пациента");
        }

        Talon talon = talonService.findTalonWithDoctorAndDepartmentById(talonId)
                .orElseThrow(() -> {
                    log.warn("Талон с ID {} не найден", talonId);
                    return new NotFoundException("Талон с id " + talonId + " не найден");
                });

        if (talon.getPatient() != null && !Objects.equals(talon.getPatient().getPersonId(), patientId)) {
            log.warn("Талон {} уже занят другим пациентом", talonId);
            throw new BadRequestException("Талон уже занят другим пациентом");
        }

        if (talon.getDatetime().isBefore(LocalDateTime.now())) {
            log.warn("Талон {} просрочен", talonId);
            throw new BadRequestException("Талон не актуален");
        }

        Doctor doctor = talon.getDoctor();
        Department department = doctor.getDepartment();

        if (!Objects.equals(patient.getMedicalOrganization().getMedicalOrganizationId(),
                department.getMedicalOrganization().getMedicalOrganizationId())) {
            log.warn("Пациент и талон из разных организаций");
            throw new BadRequestException("Пациент и талон из разных организаций");
        }

        if (Objects.equals(patient.getUserId(), doctor.getUserId())) {
            log.warn("Пациент и доктор — один и тот же пользователь");
            throw new BadRequestException("Пациент и доктор не могут быть одним лицом");
        }

        long minutesUntilTalon = Duration.between(LocalDateTime.now(), talon.getDatetime()).toMinutes();
        if (minutesUntilTalon < minutesBeforeAppointment) {
            log.warn("До приёма осталось {} минут, меньше лимита {}", minutesUntilTalon, minutesBeforeAppointment);
            throw new BadRequestException("Запись невозможна: осталось меньше " + minutesBeforeAppointment + " минут");
        }

        Long departmentId = department.getDepartmentId();
        boolean hasExistingTalon = talonService.existsActiveTalonInDepartment(patientId, departmentId);
        if (hasExistingTalon) {
            log.warn("У пациента {} уже есть активный талон в департамент {}", patientId, departmentId);
            throw new BadRequestException("У вас уже есть активная запись в этом отделении");
        }

        try {
            SignUpForTalonResp resp = patientBusinessService.getSignUpForTalon(talon, patient, patientId);

            kafkaAuditMessageClient.sendMessage(
                    kafkaAuditMessageClient.createAuditMessageDto(
                            resp.talon().organization().id(),
                            EventType.MANUAL,
                            UUID.randomUUID().toString(),
                            appName,
                            "Пользователь записался на приём",
                            principal.getName(),
                            resp.toString(),
                            Status.SUCCESS
                    )
            );

            SignUpTalonNotificationDto notificationDto = new SignUpTalonNotificationDto(resp);
            emailMessageService.sendMessageToEmail(notificationDto,
                    ContractName.SIGN_UP_RESP_TALON_RESP,
                    patientId,
                    MessageType.APPOINTMENT_NOTIFICATION);

            return resp;

        } catch (Exception e) {
            log.error("Ошибка при записи на приём: {}", e.getMessage(), e);
            throw e;
        }
    }
}
