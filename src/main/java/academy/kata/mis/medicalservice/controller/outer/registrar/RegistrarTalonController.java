package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.medicalservice.dto.contract.registrar.AssignPatientResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetDaysWithTalonsByParametersResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetTalonInfoResp;
import academy.kata.mis.medicalservice.model.enums.TalonStatusType;
import academy.kata.mis.medicalservice.model.enums.ordering.DoctorOrder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

//@PreAuthorize("hasAuthority('REGISTRAR')")
@RestController
@RequestMapping("/api/medical/registrar/talon")
public class RegistrarTalonController {


    /* todo Александр Купцов
    медрегистратор получает талоны на сегодня для своей организации

    выполнить задачу в 2 этапа
    первый этап:
     - не интегрироваться с другими микросервисами, если в ответе надо предоставить инфу например по персональным данным доктора то вернуть в отсутсвующем поле null
    второй этап
     - все те поля за которыми надо было ходить в другие микросервисы надо наполнить

    необходимо проверить:
     - медрегистратор существует
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     - авторизованный пользователь является переданным медрегистратором
    необходимо:
     - вернуть все талоны организации медрегистратора на сегодня
     */
    public GetCurrentDayTalonsResp getCurrentDayTalons(Long registrarId) {
        return null;
    }


    /*
    медрегистратор получает талоны для своей организации с параметрами

    необходимо проверить:
     - медрегистратор существует
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     - авторизованный пользователь является переданным медрегистратором
    необходимо:
     - проработать условия
     - вернуть все талоны организации медрегистратора на сегодня
     - отправить запись в аудит
     */
    public GetDaysWithTalonsByParametersResp getDaysWithTalons(Long registrarId,
                                                               int page,
                                                               int size,
                                                               LocalDate dateStart,
                                                               LocalDate dateEnd,
                                                               List<Long> departmentsId,
                                                               TalonStatusType talonStatus,
                                                               DoctorOrder doctorOrdering) {
        return null;
    }


    /*
    медрегистратор получает полную информацию по талон

    необходимо проверить:
     - медрегистратор существует
     - талон существует
     - авторизованный пользователь является переданным регистратором
     - медрегистратор имеет статус сотрудника EmployeeStatus.WORK
     - медрегистратор и талон из одной организации

    необходимо:
     - проработать респонс
     - вернуть подробную информацию по талону а это: талон, посещения, услуги, врачи (фио + должность) на  каждом приеме
     */
    public GetTalonInfoResp getTalonInfo(Long registrarId,
                                         Long talonId) {
        return null;
    }


    /*
    медрегистратор записывает пациента на талон

    необходимо проверить:
        - медрегистратор существует
        - пациент существует
        - талон существует
        - авторизованный пользователь является переданным регистратором
        - медрегистратор имеет статус сотрудника EmployeeStatus.WORK
        - медрегистратор, пациент и доктор в талоне из одной медицинской организации
        - талон не занят (patientId = null)
        - время приема в талоне должно быть не раньше, чем за n минут до записи
    необходимо выполнить:
        - записать пациента на талон
        - отправить запись в аудит
        - известить пациента письмомм на почту (и в телеграмм)
        - вернуть подробную информацию по талону
     */
    public AssignPatientResp assignPatient(Long registrarId,
                                           Long talonId,
                                           Long patientId) {
        return null;
    }
}