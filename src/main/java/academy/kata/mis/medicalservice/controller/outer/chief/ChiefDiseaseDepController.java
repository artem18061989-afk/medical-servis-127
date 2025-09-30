package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@RestController
@RequestMapping("/api/medical/chief/disease/dep")
public class ChiefDiseaseDepController {

    /* todo Игорь Карунос
     заведующий создает заболевание для отделения из справочника
     выполнить задачу в два этапа
     1 этап:
     - не ходить в другие микросервисы
     - написать тесты
     2 этап:
     - интегрируемся с другими микросервисами
     - правим тесты

     необходимо проверить что:
      - доктор существует
      - заболевание существует в справочнике
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - в сервисе структуры узнать что доктор является заведующим или ИО заведующего своего отделения
      - авторизованный пользователь является переданным доктором
      - в справочнике отделения нет такого заболевания
      - в общем справочнике у заболевания статус UsableStatus.ENABLE
     необходимо
      - создать заболевание в справочнике отделения с переданным статусом видимости
      - отправить событие в аудит
      - если заболевание создано со статусом UsableStatus.ENABLE то
        уведомить всех работающих врачей отделения заведующего через notification-service о появлении новой услуги
     */
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(Long doctorId,
                                                         Long diseaseId,
                                                         UsableStatus usableStatus) {
        return null;
    }

    /*
     заведующий удаляет заболевание отделения

     необходимо проверить что:
      - доктор существует
      - отделение существует
      - заболевание существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - доктор является заведующим или ИО заведующего переданного отделения
      - авторизованный пользователь является переданным доктором
      - в отделении есть такое заболевание
      - по заболеванию нет ни одного обращения
     необходимо
      - удалить заболевание отделения
      - отправить событие в аудит
     */
    public DeleteDiseaseDepResp deleteDiseaseDep(Long doctorId,
                                                 Long departmentId,
                                                 Long diseaseDepId) {
        return null;
    }
}