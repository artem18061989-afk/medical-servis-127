package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateMedicalServiceDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteMedicalServiceDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.UpdateMedicalServiceDepResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@RestController
@RequestMapping("/api/medical/chief/service/dep")
public class ChiefMedicalServiceDepController {

    /* todo Антон Лощев
     заведующий создает медицинскую услугу для отделения из справочника

     необходимо проверить что:
      - доктор существует
      - отделение существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - медицинская услуга существует в справочнике
      - доктор является заведующим или ИО заведующего переданного отделения
      - авторизованный пользователь является переданным доктором
      - в справочнике отделения нет такой услуги
      - в общем справочнике медицинских услуг у услуги статус UsableStatus.ENABLE
     необходимо
      - создать медицинскую услугу в справочнике отделения с переданным статусом видимости
      - отправить событие в аудит
     */
    public CreateMedicalServiceDepResp createMedicalServiceDep(long doctorId,
                                                               long departmentId,
                                                               long serviceId,
                                                               UsableStatus usableStatus) {
        return null;
    }

    /*
     заведующий редактирует медицинскую услугу отделения

     необходимо проверить что:
      - доктор существует
      - отделение существует
      - услуга существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - доктор является заведующим или ИО заведующего переданного отделения
      - авторизованный пользователь является переданным доктором
      - в отделении есть такая медицинская услуга
      - в общем справочнике у меду услуги статус UsableStatus.ENABLE
     необходимо
      - установить услуге отделения переданный статус видимости
      - отправить событие в аудит
     */
    public UpdateMedicalServiceDepResp updateMedicalServiceDep(long doctorId,
                                                               long departmentId,
                                                               long serviceDepId,
                                                               UsableStatus usableStatus) {
        return null;
    }

    /*
     заведующий удаляет мед услугу отделения

     необходимо проверить что:
      - доктор существует
      - отделение существует
      - услуга существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - доктор является заведующим или ИО заведующего переданного отделения
      - авторизованный пользователь является переданным доктором
      - в отделении есть такая услуга
      - услуга не использовалась ни в одном посещении
     необходимо
      - удалить медицинскую услугу отделения
      - отправить событие в аудит
     */
    public DeleteMedicalServiceDepResp deleteMedicalServiceDep(Long doctorId,
                                                               Long departmentId,
                                                               Long serviceDepId) {
        return null;
    }
}