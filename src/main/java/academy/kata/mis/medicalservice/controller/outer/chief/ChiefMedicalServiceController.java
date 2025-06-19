package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.medicalservice.dto.contract.chief.GetMedicalServicesByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@RestController
@RequestMapping("/api/medical/chief/service")
public class ChiefMedicalServiceController {

    /*
     заведующий получает все медицинские услуги из справочника с пагинацией, с сортировкой, с параметрами

     необходимо проверить что:
      - page >= 1
      - size >= 1
     параметры:
      - page - номер страницы (default = 1)
      - size - количество элементов на странице (default = 20)
      - serviceName - паттерн входит в имя медицинской услуги или игнорировать если не передан
      - identifier - идентификатор начинается с паттерна или игнорировать если не передан
      - orders - сортировка (может быть несколько или дефолтная)
     необходимо
      - вернуть медицинские услуги только с UsableStatus.ENABLE
      - модернизировать DirectoryOrder для использования если не сделано
      - вернуть все медицинские услуги из общего справочника которые попадают в выборку
      - вернуть общее количество элементов для текущих параметров
     */
    public GetMedicalServicesByParamResp getMedicalServicesByParam(int page,
                                                                   int size,
                                                                   String serviceName,
                                                                   String identifier,
                                                                   UsableStatus usableStatus,
                                                                   List<DirectoryOrder> orders) {
        return null;
    }
}
