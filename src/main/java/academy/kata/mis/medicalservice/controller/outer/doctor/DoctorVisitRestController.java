package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.DeleteVisitResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetVisitFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetVisitInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.UpdateVisitResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


//@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/visit")
public class DoctorVisitRestController {

    /*
     доктор получает информацию по посещению

     необходимо проверить:
      - посещение существует
      - в mis_structure_service у Employee стауеттус сотрудника EmployeeStatus.WORK
      - посещение и авторизованный доктор из одной организации
     необходимо:
      - вернуть информацию по посещению
     */
    public GetVisitInfoResp getVisitInfo(Long visitId) {
        return null;
    }

    /* todo Юлия Ирдуганова
     доктор получает полную информацию по посещению
     выполнить задачу в 2 этапа:
     1 этап - не делать запросы в другие микросервисы (если в текужеи сервисе нет инфы например по имени доктора то сэтишь null) + написать тесты
     2 этап - сделать запросы в другие микросервисы и вернуть полный респонс + поправить тесты

     необходимо проверить:
      - посещение существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - посещение и авторизованный доктор из одной организации
     необходимо:
      - вернуть информацию по посещению
     */
    public GetVisitFullInfoResp getVisitFullInfo(long visitId) {
        return null;
    }

    /*
     доктор обновляет посещение

     необходимо проверить:
      - доктор существует
      - посещение существует
      - авторизованный пользователь является переданным доктором
      - обращение к которому принадлежит посещение не имеет статус AppealStatus.BLOCKED
      - в посещении оказывал услуги переданный доктор
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - переданные id MedicalServiceDep существуют в отделении доктора и имеют статус UsableStatus.ENABLE
     необходимо:
      - изменить переданное посещение
      - если isClosed == true, то обращению в котором находится посещение установить статус AppealStatus.CLOSED
      - если isClosed == false, то обращению в котором находится посещение установить статус AppealStatus.OPEN
      - отправить событие в аудит
     */
    public UpdateVisitResp updateVisit(long doctorId,
                                       long visitId,
                                       List<Long> medicalServicesDepIds,
                                       boolean isClosed) {
        return null;
    }

    /*
     доктор удаляет посещение

     необходимо проверить:
      - доктор существует
      - посещение существует
      - авторизованный пользователь является переданным доктором
      - обращение к которому принадлежит посещение не имеет статус AppealStatus.BLOCKED
      - в посещении оказывал услуги переданный доктор
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     необходимо:
      - удалить переданное посещение
      - отправить событие в аудит
     */
    public DeleteVisitResp deleteVisit(long doctorId,
                                       long visitId) {
        return null;
    }


}
