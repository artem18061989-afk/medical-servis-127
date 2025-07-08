package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentPatientInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetCurrentUserPatientsResp;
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
@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    /*
     авторизованный пользователь получает всех пациентов которыми он является

     необходимо:
     - вернуть всех пациентов которыми является авторизованный пользователь
     */
    public GetCurrentUserPatientsResp getCurrentUserPatients() {
        return null;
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
        UUID authenticatedUserId = extractAuthenticatedUserId(principal);
        Patient patient = checkPatientAccess(patientId, authenticatedUserId);
        return patientService.getCurrentPatientInfo(patient);
    }


    //получение аутентифицированного пользователя
    private UUID extractAuthenticatedUserId(Principal principal) {
        if(principal == null) {
            log.error("Principal is null");
            throw new AuthException("Authentication data is missing");
        }

        String userId;
        try {
            userId = principal.getName();
        } catch (Exception e) {
            log.error("Failed to extract authenticated user id", e);
            throw new AuthException("Unable to extract authentication data");
        }

        if(userId == null || userId.isEmpty()) {
            log.error("User id is null or empty");
            throw new AuthException("Authentication data is missing");
        }

        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException e) {
            log.error("Failed to parse user ID as UUID: {}", userId, e);
            throw new AuthException("Invalid user ID format");
        }
    }

    //проверка авторизованный пользователь является этим пациентом и пациент существует
    private Patient checkPatientAccess(Long patientId, UUID authenticatedUserId) {
        Patient patient;

        if(patientId != null) {
            patient = patientService.findPatientById(patientId);

            if (!patient.getUserId().equals(authenticatedUserId)) {
                log.error("User {} is not authorized to access patient with ID: {}",
                        authenticatedUserId, patientId);
                throw new AuthException("User is not authorized to access patient with ID: " + patientId);
            }
        } else {
            patient = patientService.findPatientByUserId(authenticatedUserId);
        }

        return patient;

    }
}
