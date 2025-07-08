package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.contract.patient.CancelReservationResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAssignedTalonsByPatientResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetPatientTalonFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.SignUpForTalonResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient/talon")
public class PatientTalonController {

    /*
     пациент получает свои талоны на которые он записан

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
     необходимо:
      - вернуть талоны на которые записан пациент в хронологическом порядке по дате приема
     */
    public GetAssignedTalonsByPatientResp getAssignedTalonsByPatient(Long patientId) {
        return null;
    }

    /*
     пациент получает всю информацию по записи на прием

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
      - талон существует
      - талон занят переданным пациентом
     необходимо:
      - вернуть информацию по записи на прием
      - отправить в аудит
     */
    public GetPatientTalonFullInfoResp getPatientTalonFullInfo(Long patientId,
                                                               Long talonId) {
        return null;
    }

    /* todo Дольский Николай
     пациент отменяет запись на прием к врачу

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
      - талон существует
      - талон занят пациентом
     необходимо:
      - снять запись с приема
      - талон должен остаться без пациента
      - отправить пациенту информацию что запись анулирована по инициативе пациента (телеграмм и мейл)
      - отправить событие в аудит
     */
    public CancelReservationResp cancelReservation(long patientId,
                                                   long talonId) {
        return null;
    }

    /*
     пациент записывается на прием к доктору

     необходимо проверить:
      - пациент существует
      - авторизованный пользователь является пациентом
      - талон существует
      - талон не занят никаким пациентом
      - талон и пациент из одной организации
      - до начала действия талона более (параметр из проперти) минут
      - у пациента не должно быть действующих записей в текущее отделение
      - пациент и доктор не могут являться одним и тем же пользователем
     необходимо:
      - создать парамет проперти если нету - время до начала приема разрешенное к записи для пациента
      - записать пациента на прием к врачу
      - отправить пациенту информацию о том что он записался на прием к врачу (телеграмм и мейл)
      - отправить запись в аудит
     */
    public SignUpForTalonResp signUpForTalon(long patientId,
                                             long talonId) {
        return null;
    }
}
