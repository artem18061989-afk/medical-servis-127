package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
import academy.kata.mis.medicalservice.model.exception.PatientNotFoundException;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;
import java.util.UUID;

@Slf4j
@AuditClient
@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient")
@RequiredArgsConstructor
@Tag(name = "Patient API", description = "API для пациентов")
public class PatientController {
    private final PatientBusinessService patientBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;

    @Value("${spring.application.name}")
    private String appName;

    private final PatientService patientService;
    private final PatientBusinessService patientBusinessService;

    /* todo Сергей Литвиненко
     авторизованный пользователь получает всех пациентов которыми он является

     необходимо:
     - вернуть всех пациентов которыми является авторизованный пользователь
     */
    @GetMapping("/by/user")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный пользователь получит всех пациентов которыми он является")
    public GetCurrentUserPatientsResp getCurrentUserPatients(Principal principal) {
        log.debug("[getCurrentUserPatient request] principal={}", principal);

        GetCurrentUserPatientsResp response =
                patientBusinessService.getCurrentUserPatient(UUID.fromString(principal.getName()));

        log.debug("[getCurrentUserPatient] response={}", response);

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
    @GetMapping("/current")
    public GetCurrentPatientInfoResp getCurrentPatientInfo(@RequestParam Long patientId,
                                                           Principal principal) {
        log.debug("PatientId: {}. Principal: {}", patientId, principal);
        UUID authenticatedUserId = UUID.fromString(principal.getName());
        Patient patient = checkPatientAccess(patientId, authenticatedUserId);
        GetCurrentPatientInfoResp resp = patientBusinessService.getCurrentPatientInfo(patient);
        log.debug("Response for patientId {}: {}", patientId, resp);
        return resp;

    }

    public Patient checkPatientAccess(Long patientId, UUID authenticatedUserId) {
        Patient patient = patientService.findPatientById(patientId)
                .orElseThrow(() -> new PatientNotFoundException("Patient with ID: " + patientId + " not found"));

        if (!patient.getUserId().equals(authenticatedUserId)) {
            log.error("User is not authorized to access patient with ID:");
            throw new AuthException("User is not authorized to access patient");
        }
        return patient;
    }
}
