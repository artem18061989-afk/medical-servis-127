package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.medicalservice.dto.contract.chief.GetDiseasesByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@RestController
@RequestMapping("/api/medical/chief/disease")
public class ChiefDiseaseController {

    /*
     заведующий получает все заболевания из справочника с пагинацией, с сортировкой, с параметрами

     необходимо проверить что:
      - page >= 1
      - size >= 1
     параметры:
      - page - номер страницы (default = 1)
      - size - количество элементов на странице (default = 20)
      - diseaseName - паттерн входит в имя заболевания или игнорировать если не передан
      - identifier - идентификатор начинается с паттерна или игнорировать если не передан
      - orders - сортировка (может быть несколько или дефолтная)
     необходимо
      - вернуть заболевания только с UsableStatus.ENABLE
      - модернизировать DiseaseOrder для использования если не сделано
      - вернуть все заболевания из общего справочника которые попадают в выборку
      - вернуть общее количество элементов для текущих параметров
      - проверить что доктор имеет статус работающего в сервисе структуры
     */
    public GetDiseasesByParamResp getDiseasesByParam(int page,
                                                     int size,
                                                     String diseaseName,
                                                     String identifier,
                                                     UsableStatus usableStatus,
                                                     List<DirectoryOrder> orders) {
        return null;
    }
}
