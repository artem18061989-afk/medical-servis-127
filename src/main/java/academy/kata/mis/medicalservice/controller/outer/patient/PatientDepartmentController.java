package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient/department")
public class PatientDepartmentController {

    /* todo Яков Мамунц
    пациент получает все отделения

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
    необходимо:
     - создать если нету переменную в проперти (область видимости талонов пациентом - scope) и назначить значение 14
     - вернуть все отделения из учреждения пациента в которых есть хотя бы один свободный талон в диапазоне от сейчас до + scope пациента
     */
    public GetDepartmentsResp getDepartments(Long patientId) {

        return null;
    }

}

