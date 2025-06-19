package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAllSamplesByDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/sample")
public class DoctorSamplesController {

    /*
     доктор получает все шаблоны для конкретного заболевания

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является этим доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - заболевание существует в справочнике отделения
      - заболевание в справочнике отделения и в общем справочнике имеет статус UsableStatus.ENABLE
      - заболевание находится в отделении где находится доктор
     необходимо:
      - вернуть шаблоны
     */
    public GetAllSamplesByDiseaseDepResp getAllSamplesByDiseaseDep(Long diseaseDepId,
                                                                   Long doctorId) {
        return null;
    }

    /*
     доктор получет конкретный шаблон для заболевания

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является этим доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - шаблон существует
      - шаблон находится в отделении где находится доктор
     необходимо:
      - вернуть шаблон
     */
    public GetSampleByIdResp getSampleById(Long doctorId,
                                           Long sampleId) {
        return null;
    }
}