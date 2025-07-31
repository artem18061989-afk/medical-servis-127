package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.service.PatientService;
import jakarta.ws.rs.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.*;

@PreAuthorize("hasAuthority('PATIENT')")
@Slf4j
@RestController
@RequestMapping("/api/medical/patient/department")
@RequiredArgsConstructor
public class PatientDepartmentController {

    private final PatientService patientService;
    private final StructureFeignClient structureFeignClient;


    /* todo Яков Мамунц
    пациент получает все отделения

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
    необходимо:
     - создать если нету переменную в проперти (область видимости талонов пациентом - scope) и назначить значение 14
     - вернуть все отделения из учреждения пациента в которых есть хотя бы один свободный талон в диапазоне от сейчас до + scope пациента
     */


    @Value("${patient.talon.visibility.days}")
    private int patientScopeDays;

    @GetMapping("/by/{patientId}")
    public GetDepartmentsResp getDepartments(@PathVariable Long patientId) {
        log.debug("[getDepartments request] patientId={}", patientId);


        Patient patient = patientService.findPatientById(patientId)
                .orElseThrow(() -> new NotFoundException("Not found patient with id: " + patientId));

        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUserId = (UUID) authentication.getPrincipal();
        if (!patient.getUserId().equals(authUserId)) {
            throw new AuthException("Unauthorized patient with id: " + patient.getUserId());
        }

        Set<Department> medDepartments = patient.getMedicalOrganization().getDepartments();
        Set<Long> departmentsIds = new HashSet<>();

        for (Department department : medDepartments) {
            doctorsLoop:
            for (Doctor doc : department.getDoctors()) {
                for (Talon talon : doc.getTalons()) {
                    if (isValidFreeTalon(talon)) {
                        departmentsIds.add(department.getDepartmentId());
                        break doctorsLoop;
                    }
                }
            }
        }

        return new GetDepartmentsResp(createDepartmentsShortDto(departmentsIds));
    }

    private List<DepartmentShortDto> createDepartmentsShortDto(Set<Long> departmentsIds) {

        Map<Long, String> departmentNamesByIds = structureFeignClient.getDepartmentNamesByIds(departmentsIds).departmentNames();
        List<DepartmentShortDto> departmentsShortDto = new ArrayList<>();

        for (Map.Entry<Long, String> entry : departmentNamesByIds.entrySet()) {
            departmentsShortDto.add(new DepartmentShortDto(entry.getKey(), entry.getValue()));
        }
        return departmentsShortDto;
    }

    private boolean isValidFreeTalon(Talon talon) {
        if (talon.getPatient() != null) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime scopeEnd = now.plusDays(patientScopeDays);
        LocalDateTime talonDateTime = talon.getDatetime();

        return !talonDateTime.isBefore(now) && !talonDateTime.isAfter(scopeEnd);
    }

}

