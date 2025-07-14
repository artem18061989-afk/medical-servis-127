package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorTalonsByParamResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

//@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/talon")
public class DoctorTalonController {

    /* todo Евгений Куракин
     доктор получает свои талоны на сегодня

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является переданным доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     необходимо:
      - вернуть все талоны доктора на сегодняшний день отсортированные по времени приема
     */
    public GetDoctorCurrentDayTalonsResp getDoctorCurrentDayTalons(Long doctorId) {
        return null;
    }

    /*
    доктор получает свои талоны по параметрам

    необходимо проверить:
     - size >= 1
     - page >= 1
     - доктор существует
     - авторизованный пользователь является переданным доктором
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
    параметры:
     - page - номер страницы (default = 1)
     - size - количество элементов на странице (дни) (default = 3)
     - dateStart - дата начала поиска (если не передана то используем старт сегодня)
     - dateEnd - дата окончания поиска (если не передана то использовать максимальную область видимости доктора)
     - order - сортировка (дефолтная если не предеана)
    необходимо
     - создать параметр проперти - максимальной области дней видимости доктора (если нет) со значением 14
     - вернуть все дни доктора с талонами в которых есть хотя бы один талон с пагинацией дней в переданном диапазоне дней
     - вернуть общее количество элементов для текущих параметров
     */
    public GetDoctorTalonsByParamResp getDoctorTalonsByParam(Long doctorId,
                                                             int size,
                                                             int page,
                                                             LocalDateTime dateStart,
                                                             LocalDateTime dateEnd,
                                                             TalonOrder daysOrder,
                                                             TalonOrder talonsOrder) {
        return null;
    }

    /* todo Михаил Солодейников
     доктор получает полную информацию о талоне

     необходимо проверить:
      - талон существует
      - авторизованный пользователь является доктором-владельцем талона
     */
    public GetTalonInfoResp getTalonFullInfo(Long talonId) {
        return null;
    }

}