package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.contract.patient.GetOrganizationInfoResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient/organization")
public class PatientOrganizationController {

    /*
    Пациент получает информацию о старших сотрудниках лечащей организации

    необходимо проверить что:
    - пациент существует
    - авторизованный пользователь является переданным пациентом

    необходимо сделать:
    - получить информацию по лечащей организации переданного пациента
    - получает информацию по управленцам организации переданного пациента
     */
    public GetOrganizationInfoResponse getOrganizationInfo(Long patientId) {
        return null;
    }
}
