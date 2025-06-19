package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetMedicalServicesDepByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/service/dep")
public class DoctorMedicalServicesDepController {

    /*
     доктор получает медицинские услуги своего отделения с пагинацией, с сортировкой, с параметрами
     делаешь задачу в 3 этапа
     1 этап
     - получаешь все услуги без пагинации и сортировок и параметров - просто все услуги отделения доктора /
     - покрываешь тестами /
     2 этап
     - добавляешь пагинацию, сортировки и все условия /
     - правишь тесты /
     3 этап
     - отправляешь запись в аудит о проделаннном событии
     - добавляешь 3 параметр булеан флаг по умолчанию фолз
     - если булеан флаг то передаешь в репорт сервис все услуги с переданными параметрами но без пагинации
     - там формируешь exel файл и отправляешь его в file-api-service для хранения
     - ссылку на файл передаешь в notification-service для скачивания

     необходимо проверить что:
      - page >= 1 /
      - size >= 1 /
      - доктор существует /
      - авторизованный пользователь является переданным доктором /
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK /

     параметры:
      - page - номер страницы (default = 1) /
      - size - количество элементов на странице (default = 20) /
      - serviceName - паттерн входит в имя медицинской услуги или игнорировать если не передан /
      - identifier - идентификатор начинается с паттерна или игнорировать если не передан /
      - order - сортировка (может быть несколько или дефолтная) /
      - usableStatus - статус /
     необходимо
      - модернизировать DirectoryOrder для использования если не сделано
      - вернуть все медицинские услуги отделения которые попадают в выборку
      - вернуть общее количество элементов для текущей выборки
     */
    public ResponseEntity<GetMedicalServicesDepByParamResp> getMedicalServicesDepByParam(int page,
                                                                                         int size,
                                                                                         Long doctorId,
                                                                                         String serviceName,
                                                                                         String identifier,
                                                                                         List<DirectoryOrder> order,
                                                                                         UsableStatus usableStatus) {
        return null;
    }
}

