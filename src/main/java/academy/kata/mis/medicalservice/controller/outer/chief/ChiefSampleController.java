package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateSampleResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteSampleResp;
import academy.kata.mis.medicalservice.dto.contract.chief.UpdateSampleResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@RestController
@RequestMapping("/api/medical/chief/sample")
public class ChiefSampleController {

    /* todo Бикметов Фаиль
    заведующий создает шаблон для конкретного заболевания

    необходимо проверить:
     - заболевание существует в справочнике отделения
     - заболевание в справочнике отделения и в общем справочнике имеет статус UsableStatus.ENABLE
     - авторизованный пользователь является заведующим или ИО заведующего в отделении где находится заболевание
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     - все переданные услуги существуют в справочнике отделения
     - все переданные услуги имеют статус UsableStatus.ENABLE в справочнике отделения и общем справочнике услуг
    необходимо:
     - создать шаблон
     - отправить событие в аудит
    */
    public CreateSampleResp createSample(long diseaseDepId,
                                         String name,
                                         String description,
                                         List<Long> medicalServicesDepId) {
        return null;
    }

    /*
    заведующий редактирует шаблон для конкретного заболевания

    необходимо проверить:
     - шаблон существует
     - авторизованный пользователь является заведующим или ИО заведующего в отделении где находится шаблон
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     - все переданные услуги существуют в справочнике отделения
     - все переданные услуги имеют статус UsableStatus.ENABLE в справочнике отделения и общем справочнике услуг
    необходимо:
     - редактировать шаблон
     - отправить событие в аудит
    */
    public UpdateSampleResp updateSample(long sampleId,
                                         String name,
                                         String description,
                                         List<Long> medicalServicesDepId) {
        return null;
    }

    /*
    заведующий удаляет шаблон для конкретного заболевания

    необходимо проверить:
     - шаблон существует
     - авторизованный пользователь является заведующим или ИО заведующего в отделении где находится шаблон
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
    необходимо:
     - удалить шаблон
     - отправить событие в аудит
    */
    public DeleteSampleResp deleteSample(long sampleId) {
        return null;
    }
}
