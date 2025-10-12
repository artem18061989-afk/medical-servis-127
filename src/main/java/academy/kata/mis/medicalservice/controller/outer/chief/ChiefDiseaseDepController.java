package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.service.ChiefDiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.security.Principal;

@RestController
@RequestMapping("/api/medical/chief/disease/dep")
@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@Slf4j
@RequiredArgsConstructor
public class ChiefDiseaseDepController {
    private final ChiefDiseaseDepBusinessService chiefDiseaseDepBusinessService;
    private final DoctorService doctorService;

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
    @PostMapping("/create-or-update")
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(@RequestParam Long doctorId,
                                                         @RequestParam Long diseaseId,
                                                         @RequestParam UsableStatus usableStatus,
                                                         Principal principal) {
        log.info("Запрос на создание заболевания: doctorId={}, diseaseId={}, status={}, user={}",
                doctorId, diseaseId, usableStatus, principal.getName());

        Doctor doctor = doctorService.findDoctorById(doctorId);

        // Проверка: userId доктора должен совпадать с userId из Principal
        if (!principal.getName().equals(doctor.getUserId().toString())) {
            throw new AuthException("Доктор не совпадает с авторизованным пользователем");
        }

        return chiefDiseaseDepBusinessService.createOrUpdateDiseaseDep(doctorId, diseaseId, usableStatus);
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
    @DeleteMapping("/delete")
    public DeleteDiseaseDepResp deleteDiseaseDep(@RequestParam Long doctorId,
                                                 @RequestParam Long departmentId,
                                                 @RequestParam Long diseaseDepId,
                                                 Principal principal) {
        log.info("Запрос на удаление заболевания: doctorId={}, departmentId={}, diseaseDepId={}, user={}",
                doctorId, departmentId, diseaseDepId, principal.getName());

        Doctor doctor = doctorService.findDoctorById(doctorId);

        if (!principal.getName().equals(doctor.getUserId().toString())) {
            throw new AuthException("Доктор не совпадает с авторизованным пользователем");
        }

        return chiefDiseaseDepBusinessService.deleteDiseaseDep(doctorId, departmentId, diseaseDepId);
    }
}