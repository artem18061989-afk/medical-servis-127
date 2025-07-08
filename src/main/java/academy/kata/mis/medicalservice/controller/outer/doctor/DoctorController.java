package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentDoctorInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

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
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        response.organizations().get(0).organization().id(),
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор получил информацию о себе",
                        principal.getName(),
                        response.toString(),
                        Status.SUCCESS));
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
    public GetCurrentDoctorInfoResp getCurrentDoctorInfo(@RequestParam("doctorId") Long doctorId) {

        //логируем входные параметры
        log.debug("[getCurrentDoctorInfo request] doctorId={}", doctorId);

        GetCurrentDoctorInfoResp response = doctorBusinessService.getCurrentDoctorInfo(doctorId);

        //логируем респонс
        log.debug("[getCurrentDoctorInfo] response={}", response);

        //отправляем запись в аудит
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        response.medicalOrganization().id(),
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор получил информацию о себе",
                        doctorService.findDoctorById(doctorId).toString(),
                        response.toString(),
                        Status.SUCCESS));

        return  response;
    }

}
