package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.security.Principal;
import java.util.UUID;

@Slf4j
@AuditClient
@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/patient")
@Tag(name = "Patient API", description = "API для пациентов")
public class PatientController {
    private final PatientBusinessService patientBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;

    @Value("${spring.application.name}")
    private String appName;

    /*
     авторизованный пользователь получает всех пациентов которыми он является

     необходимо:
     - вернуть всех пациентов которыми является авторизованный пользователь
     */
    @GetMapping("/by/user")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный пользователь получит всех пациентов которыми он является")
    public GetCurrentUserPatientsResp getCurrentUserPatients(Principal principal) {
        //логируем входные параметры
        log.debug("[getCurrentUserPatient request] principal={}", principal);

        /*
        тут возможна валидация
         */

        //бизнес сервис выполняет основную бизнес задачу
        GetCurrentUserPatientsResp response =
                patientBusinessService.getCurrentUserPatient(UUID.fromString(principal.getName()));

        //логируем респонс
        log.debug("[getCurrentUserPatient] response={}", response);

        //отправляем запись в аудит
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        response.patients().get(0).organization().id(),
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Пациент получил информацию о себе",
                        principal.getName(),
                        response.toString(),
                        Status.SUCCESS));
        return response;




    }

    /* todo Супхонидин Супхонидинов
    пациент получает информацию о себе

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
    необходимо:
     - вернуть информацию о пациенте
     */
    public GetCurrentPatientInfoResp getCurrentPatientInfo(Long patientId) {
        return null;
    }
}
