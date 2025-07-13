package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDiseaseDepByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/disease/dep")
public class DoctorDiseaseDepController {

    /* todo Александр Супхонидинов
     доктор получает открытые заболевания своего отделения с пагинацией, с сортировкой, с параметрами

     необходимо проверить что:
      - page >= 1
      - size >= 1
      - доктор существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
     параметры:
      - page - номер страницы (default = 1)
      - size - количество элементов на странице (default = 20)
      - diseaseName - паттерн входит в имя заболевания или игнорировать если не передан
      - identifier - идентификатор начинается с паттерна или игнорировать если не передан
      - order - сортировка (может быть несколько или дефолтная)
      - usableStatus - статус
     необходимо
      - модернизировать DiseaseOrder для использования если не сделано
      - вернуть все заболевания которые попадают в выборку
      - вернуть общее количество элементов для текущей выборки
     */
    public GetDiseaseDepByParamResp getDiseaseDepByParam(int page,
                                                         int size,
                                                         long doctorId,
                                                         String diseaseName,
                                                         String identifier,
                                                         List<DirectoryOrder> order,
                                                         UsableStatus usableStatus) {
        return null;
    }

}
