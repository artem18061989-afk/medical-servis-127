package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDoctorInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDoctorsResp;
import academy.kata.mis.medicalservice.dto.entity.talon.DailyFreeTalonsDto;
import academy.kata.mis.medicalservice.model.enums.ordering.DateOrder;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

//@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient/doctor")
public class PatientDoctorController {

    /*
    пациент получает докторов отделения с талонами

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является пациентом
     - отделение существует
     - пациент и отделение из одной организации
     - переданные даты в хронологическом порядке
    параметры:
     - dateStart - начало поиска. если не передан использовать сейчас
     - dateEnd - конец поиска. если не передан использовать максимальную область видимости талонов пациентом
     - departmentId - если не передан то искать во всех отделениях учреждения пациента
     - order - направление сортировки по дате
    необходимо:
     - создать параметр в проперти если нету - область видимости талонов пациентом и задать значение 14
     - вернуть всех врачей у которых есть свободные талоны в переданный период
     */
    public GetDoctorsResp getDoctors(Long patientId,
                                     Long departmentId,
                                     DateOrder order,
                                     LocalDateTime dateStart,
                                     LocalDateTime dateEnd) {
        return null;
    }


    /* todo Кутманбек Рыскулов
    пациент полчает свободные талоны доктора в временном диапазоне, с пагинацией, с сортировкой

    необходмо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
     - доктор существует
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     - пациент и доктор из одной организации
     - переданные даты в хронологическом порядке
    параметры:
     - dateStart - дата начала поиска. если не передана - использвать сейчас
     - dateEnd - дата конца поиска. если не передана - использовать сейчас + область видимости талонов пацентом
     - count - количество дней на странице (по умолчанию 3)
     - page - номер страницы (по умолчанию 1)
     - order - направление сортировки по дате
    необходимо:
     - создать параметр в проперти если нету - область видимости талонов пациентом и задать значение 14
     - вернуть свободные талоны доктора сгруппированные по дням с пагинацией
     */
    public ResponseEntity<Page<DailyFreeTalonsDto>> getDoctorsTalons(Long patientId,
                                                                     Long doctorId,
                                                                     LocalDateTime dateStart,
                                                                     LocalDateTime dateEnd,
                                                                     int page,
                                                                     int count,
                                                                     DateOrder order) {
        return null;
    }

    /*
    пациент получает информацию по доктору

    необходмо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
     - доктор существует
     - пациент и доктор из одной организации
     */
    public GetDoctorInfoForPatientResp getDoctorInfoForPatient(long patientId,
                                                               long doctorId) {
        return null;
    }
}