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
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.MedicalOrganization;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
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

    /*
     пациент получает свои талоны на которые он записан

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
     необходимо:
      - вернуть талоны на которые записан пациент в хронологическом порядке по дате приема
     */
    public GetAssignedTalonsByPatientResp getAssignedTalonsByPatient(Long patientId) {
        return null;
    }

    /*
     пациент получает всю информацию по записи на прием

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
      - талон существует
      - талон занят переданным пациентом
     необходимо:
      - вернуть информацию по записи на прием
      - отправить в аудит
     */
    public GetPatientTalonFullInfoResp getPatientTalonFullInfo(Long patientId,
                                                               Long talonId) {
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
    @GetMapping("/sign/up")
    @Operation(summary = "записаться на прием к доктору",
            description = "Авторизированный пользователь записывается на прием к врачу совей мед организации и департамента")
    public SignUpForTalonResp signUpForTalon(@RequestParam long patientId, @RequestParam long talonId, Principal principal) {

        UUID userId = UUID.fromString(principal.getName());
        Patient patient = patientService.findPatientByPersonId(patientId)
                .orElseThrow(() -> {
                    log.warn("Пациент с ID {} не найден", patientId);
                    return new NotFoundException("Пациент с id " + patientId + " не найден");
                });

        if (!userId.equals(patient.getUserId())) {
            log.warn("авторизированный пользователь пытается получить данные пациента {}", patientId);
            throw new BadRequestException("авторизированный пользователь пытается получить данные пациента " +
                    patientId);
        }

        Talon talon = talonService.findTalonById(talonId)
                .orElseThrow(() -> {
                    log.warn("Талон с ID {} не найден", talonId);
                    return new NotFoundException("Талон с id " + talonId + " не найден");
                });

        if (talon.getPatient() != null && talon.getPatient().getPersonId() != patientId) {
            log.warn("Талон с id {} уже занят другим пациентом", talonId);
            throw new BadRequestException("Талон уже занят другим пациентом");
        }

        if (talon.getDatetime().isBefore(LocalDateTime.now())) {
            log.warn("Талон номер {} не актуален", talonId);
            throw new BadRequestException("Талон номер " + talonId + " не актуален");
        }

        Doctor doctor = doctorService.findDoctorByEmployeeId(talon.getDoctor().getEmployeeId())
                .orElseThrow(() -> {
                    log.warn("Доктор с ID {} не найден", talon.getDoctor().getEmployeeId());
                    return new NotFoundException("Доктор в талоне не найден");
                });

        MedicalOrganization talonOrg = doctor.getDepartment().getMedicalOrganization();
        if (!Objects.equals(
                patient.getMedicalOrganization().getMedicalOrganizationId(),
                talonOrg.getMedicalOrganizationId())) {
            log.warn("Пациент и талон из разных организаций");
            throw new BadRequestException("Пациент и талон из разных организаций");
        }

        if (patient.getUserId().equals(doctor.getUserId())) {
            log.warn("Ошибка! Пациент и доктор это один и тот же человек");
            throw new BadRequestException("Ошибка! Пациент и доктор это один и тот же человек");
        }

        //Валидация времени до записи
        long minutesUntilTalon = Duration.between(LocalDateTime.now(), talon.getDatetime()).toMinutes();
        if (minutesUntilTalon < minutesBeforeAppointment) {
            log.warn("До приёма осталось {} минут, что меньше лимита {} минут",
                    minutesUntilTalon, minutesBeforeAppointment);
            throw new BadRequestException("Запись невозможна: осталось меньше " +
                    minutesBeforeAppointment + " минут до приёма.");
        }

        //Аудит и отправка email
        try {
            SignUpForTalonResp resp = patientBusinessService.getSignUpForTalon(patientId, talonId);
            kafkaAuditMessageClient.sendMessage(
                    kafkaAuditMessageClient.createAuditMessageDto(
                            resp.talon().organization().id(),
                            EventType.MANUAL,
                            UUID.randomUUID().toString(),
                            appName,
                            "Пользователь записался на прием",
                            principal.getName(),
                            resp.toString(),
                            Status.SUCCESS
                    ));
            SignUpTalonNotificationDto notificationDto = new SignUpTalonNotificationDto(resp);
            emailMessageService.sendMessageToEmail(notificationDto, ContractName.SIGN_UP_RESP_TALON_RESP, patientId, MessageType.APPOINTMENT_NOTIFICATION);
            return resp;
        } catch (Exception e) {
            log.warn("Ошибка в бизнес сервисе");
            throw e;
        }
    }
}
