package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.PatientNotFoundException;
import academy.kata.mis.medicalservice.service.DepartmentBusinessService;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.UUID;

@PreAuthorize("hasAuthority('PATIENT')")
@Slf4j
@RestController
@RequestMapping("/api/medical/patient/department")
@RequiredArgsConstructor
public class PatientDepartmentController {

    @Value("${patient.talon.visibility.days}")
    private int patientScopeDays;

    private final PatientService patientService;
    private final DepartmentBusinessService departmentBusinessService;



    /* todo Яков Мамунц
    пациент получает все отделения

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
    необходимо:
     - создать если нету переменную в проперти (область видимости талонов пациентом - scope) и назначить значение 14
     - вернуть все отделения из учреждения пациента в которых есть хотя бы один свободный талон в диапазоне от сейчас до + scope пациента
     */


    @GetMapping("/by/{patientId}")
    public GetDepartmentsResp getDepartments(@PathVariable Long patientId, Principal principal) {

        log.debug("[getDepartments request] patientId={} with principal={}", patientId, principal);
        Patient patient = patientService.findPatientById(patientId)
                .orElseThrow(
                        () -> {
                            log.error("Not found patient with id: : {}", patientId);
                            return new PatientNotFoundException("Not found patient with id: " + patientId);
                        });

        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUserId = (UUID) authentication.getPrincipal();
        if (!patient.getUserId().equals(authUserId)) {
            log.error("Unauthorized patient with id: {}", patient.getUserId());
            throw new AuthException("Unauthorized patient with id: " + patient.getUserId());
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime scopeEnd = now.plusDays(patientScopeDays);

        GetDepartmentsResp response = new GetDepartmentsResp(
                departmentBusinessService.getDepartmentsWithFreeTalonsByPatientIdAndDatetimeBetween(patientId, now, scopeEnd));

        log.debug("[getDepartments] response={}", response);
        return response;
    }


}

