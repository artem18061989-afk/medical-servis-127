package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.emailmessageclient.config.EmailMessageClientProperties;
import academy.kata.mis.emailmessageclient.model.enums.MessageType;
import academy.kata.mis.emailmessageclient.service.KafkaEmailMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentDoctorInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.kafka.TypedKafkaMessage;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.DoctorStatusException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

import static academy.kata.mis.emailmessageclient.model.enums.MessageType.REPORT_NOTIFICATION;

@Slf4j
@AuditClient
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor")
@Tag(name = "Doctor API", description = "API для докторов")
public class DoctorController {

    private final DoctorBusinessService doctorBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final DoctorService doctorService;
    private final StructureFeignClient structureFeignClient;
    private final KafkaEmailMessageClient kafkaEmailMessageClient;
    private final EmailMessageClientProperties properties;

    @Value("${spring.application.name}")
    private String appName;

    /*
    текущий авторизованный пользователь получает информацию о докторах которыми он является

    необходимо:
     - вернуть всех докторов которыми является текущий авторизованный пользователь
     - вернуть только тех у которых в mis_structure_service у Employee статус сотрудников EmployeeStatus.WORK
     - отправить в аудит событие
     */

    @GetMapping("/by/user")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный пользователь получит информацию о том, какими докторами он является")
    public GetCurrentUserDoctorsResp getCurrentUserDoctors(Principal principal) {
        //логируем входные параметры
        log.debug("[getCurrentUserDoctors request] principal={}", principal);

        /*
        тут возможна валидация
         */

        //бизнес сервис выполняет основную бизнес задачу
        GetCurrentUserDoctorsResp response =
                doctorBusinessService.getCurrentUserDoctors(UUID.fromString(principal.getName()));

        //логируем респонс
        log.debug("[getCurrentUserDoctors] response={}", response);

        //отправляем запись в аудит
        long organizationId = response.organizations().get(0).organization().id();
        String userName = principal.getName();

        sendMessageToAuditClient(response, organizationId, userName);

        return response;
    }

    /* todo Михайлова Юлия
    доктор получает информацию о себе
    выполнить задачу в 2 этапа:
    1 этап:
    - не делать запросы в другие микросервисы
    - во все поля респонса которые наполняются из других микросервисов предать null
    - написать тесты
    2 этап:
    - добавить интеграцию с другими сервисами
    - полностью наполнить респонс
    - править тесты

    необходимо проверить что:
     - доктор существует
     - авторизованный пользователь является переданным доктором
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     */
    @GetMapping("/by/doctor")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный доктор получает информацию о себе, занимаемой позици, организации, здании и кабинете")
    public GetCurrentDoctorInfoResp getCurrentDoctorInfo(
            @RequestParam("doctor_id") Long doctorId,
            @RequestParam(name = "email_flag", required = false, defaultValue = "false") boolean emailFlag) {
        log.debug("[GetCurrentDoctorInfo request] doctorId={}", doctorId);
        UUID principalUUID = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());
        Doctor doctor = Optional.ofNullable(doctorService.findDoctorById(doctorId))
                .orElseThrow(() -> {
                    log.error("[GetCurrentDoctorInfo] Doctor with employeeId = {} is not present in database.", doctorId);
                    return new NotFoundException("Doctor is not present in database.");
                });
        UUID doctorsUUID = doctor.getUserId();
        String userName = doctorsUUID.toString();
        if (!principalUUID.equals(doctorsUUID)) {
            log.error("[GetCurrentDoctorInfo] Doctor {} is not authorized. Principal UUID = {}", doctor, principalUUID);
            throw new AuthException("Doctor is not authorized.");
        }
        GetEmployeeStatusDto getEmployeeStatusDto = structureFeignClient.getEmployeeStatusByEmployeeId(doctorId);
        if (!EmployeeStatus.WORK.name().equals(getEmployeeStatusDto.status())) {
            log.error("[GetCurrentDoctorInfo] Doctor with employeeId {} has 'FIRED' status.", doctorId);
            throw new DoctorStatusException("Doctor had been fired. Information about doctor is not accessible.");
        }
        GetCurrentDoctorInfoResp response = doctorBusinessService.getCurrentDoctorInfo(doctorId);
        log.debug("[GetCurrentDoctorInfo] response = {}", response);
        if (emailFlag) {
            long personId = response.person().personId();
            sendMessageToEmail(response, "GetCurrentDoctorInfoResp", personId, REPORT_NOTIFICATION);
        } else {
            log.debug("[GetCurrentDoctorInfo] Message wasn't sent to Kafka. [emailFlag] is 'false'");
        }
        long organizationId = response.medicalOrganization().id();
        sendMessageToAuditClient(response, organizationId, userName);
        log.debug("[AuditClient] Message has been sent to auditClient = {}", response);

        return  response;
    }

    private <T> void sendMessageToEmail(T response, String type, Long personID, MessageType messageType){
        String topic = properties.getSendEmailMessageTopic();
        if (!properties.isEnableEmailMessageClient() || personID == null || personID <= 0) {
            log.debug("[sendMessageToEmail] Impossible to send message to Kafka. personID={}, enableEmailMessageClient={}", personID, properties.isEnableEmailMessageClient());
            log.debug("Message: {}", response);
            return;
        }
        TypedKafkaMessage<T> kafkaMessage = new TypedKafkaMessage<>(type, personID, response);
        try {
            kafkaEmailMessageClient.sendEmailNotification(kafkaMessage, messageType);
            log.debug("[Kafka] Message has been sent to kafka topic: {}. Message: {}",
                        topic, kafkaMessage);
        } catch (Exception e) {
            log.error("[Kafka] Failed to send message to Kafka topic: {}. Error: {}",
                        topic, e.getMessage(), e);
        }
    }

    private <T> void sendMessageToAuditClient(T response, long organizationId, String userName) {
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        organizationId,
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор получил информацию о себе",
                        userName,
                        response.toString(),
                        Status.SUCCESS));
    }

}
