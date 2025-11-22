package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.request.chief.CreateOrUpdateDiseaseDepRequest;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.kafka.producer.KafkaNotificationProducer;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.service.ChiefDiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import academy.kata.mis.medicalservice.dto.contract.notification.NotificationMessageDto;


import java.security.Principal;
import java.util.UUID;

@RestController
@RequestMapping("/api/medical/chief/disease/dep")
@PreAuthorize("hasAnyAuthority('CHIEF_DOCTOR')")
@Slf4j
@RequiredArgsConstructor
@AuditClient
public class ChiefDiseaseDepController {
    private final ChiefDiseaseDepBusinessService chiefDiseaseDepBusinessService;
    private final DoctorService doctorService;
    private final DoctorBusinessService doctorBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final KafkaNotificationProducer kafkaNotificationProducer;
    private final StructureFeignClient structureFeignClient;
    private final DiseaseDepService diseaseDepService;


    @Value("${spring.application.name}")
    private String appName;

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
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(
            @RequestBody CreateOrUpdateDiseaseDepRequest request,
            Principal principal) {

        log.debug("Запрос на создание/обновление заболевания: doctorId={}, diseaseId={}, status={}, user={}",
                request.doctorId(), request.diseaseId(), request.usableStatus(), principal.getName());

        // 1. Доктор существует
        Doctor doctor = doctorService.findDoctorById(request.doctorId());

        // 2. Авторизованный пользователь совпадает с доктором
        if (!principal.getName().equals(doctor.getUserId().toString())) {
            throw new AuthException("Доктор не совпадает с авторизованным пользователем");
        }

        // 3. Сотрудник активен
        var statusDto = structureFeignClient.getEmployeeStatusByEmployeeId(doctor.getEmployeeId());
        if (statusDto == null || !"WORK".equals(statusDto.status())) {
            throw new BusinessValidationException("Сотрудник не является действующим");
        }

        // 4. Доктор — заведующий или ИО заведующего
        Long departmentId = doctor.getDepartment().getDepartmentId();
        if (!structureFeignClient.isChiefOrIoChief(doctor.getEmployeeId(), departmentId)) {
            throw new BusinessValidationException("Доктор не является заведующим или ИО заведующего");
        }

        // 5. Заболевание существует
        Disease disease = diseaseDepService.findDiseaseByIdOrThrow(request.diseaseId());

        // 6. Статус заболевания ENABLE
        if (disease.getUsableStatus() != UsableStatus.ENABLE) {
            throw new BusinessValidationException("Заболевание недоступно (DISABLE)");
        }

        // 8. Вызов бизнес‑сервиса
        CreateDiseaseDepResp response = chiefDiseaseDepBusinessService.createOrUpdateDiseaseDep(
                doctor, disease, request.usableStatus()
        );

        // 9. Аудит
        sendMessageToAuditClient(response,
                doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                principal.getName(),
                EventType.MANUAL,
                "Создание/обновление заболевания в отделении");

        // 10. Уведомление врачей
        if (response.diseaseDep().usableStatus() == UsableStatus.ENABLE) {
            notifyDoctorsOfDepartment(doctor, "В вашем отделении новая услуга: " + response.diseaseDep().name());
        }

        return response;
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

     необходимо:
      - удалить заболевание отделения
      - отправить событие в аудит
      - уведомить всех работающих врачей отделения заведующего через notification-service об удалении услуги
     */
    @DeleteMapping("/delete/{doctorId}/{diseaseDepId}")
    public DeleteDiseaseDepResp deleteDiseaseDep(@PathVariable Long doctorId,
                                                 @PathVariable Long diseaseDepId,
                                                 Principal principal) {
        log.debug("Запрос на удаление заболевания: doctorId={}, diseaseDepId={}, user={}",
                doctorId, diseaseDepId, principal.getName());

        // 1. Доктор существует
        Doctor doctor = doctorService.findDoctorById(doctorId);

        // 2. Авторизованный пользователь совпадает с доктором
        if (!principal.getName().equals(doctor.getUserId().toString())) {
            throw new AuthException("Доктор не совпадает с авторизованным пользователем");
        }

        // 3. Сотрудник активен
        var statusDto = structureFeignClient.getEmployeeStatusByEmployeeId(doctor.getEmployeeId());
        if (statusDto == null || !"WORK".equals(statusDto.status())) {
            throw new BusinessValidationException("Сотрудник не является действующим");
        }

        // 4. Доктор — заведующий или ИО заведующего
        Long departmentId = doctor.getDepartment().getDepartmentId();
        if (!structureFeignClient.isChiefOrIoChief(doctor.getEmployeeId(), departmentId)) {
            throw new BusinessValidationException("Доктор не является заведующим или ИО заведующего");
        }

        // 5. В отделении есть такое заболевание
        DiseaseDep diseaseDep = diseaseDepService.findByIdAndDepartmentId(diseaseDepId, departmentId);

        // 6. Проверка, что не DISABLE
        if (diseaseDep.getUsableStatus() == UsableStatus.DISABLE) {
            throw new BusinessValidationException("Заболевание уже отключено");
        }

        // 7. Проверка обращений
        if (diseaseDepService.hasAnyAppeals(diseaseDepId)) {
            throw new BusinessValidationException("Невозможно удалить заболевание: есть обращения");
        }

        // 8. Вызов бизнес‑сервиса
        DeleteDiseaseDepResp response = chiefDiseaseDepBusinessService.deleteDiseaseDep(doctor, diseaseDepId);

        // 9. Аудит
        sendMessageToAuditClient(response,
                doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                principal.getName(),
                EventType.MANUAL,
                "Удаление заболевания из отделения");

        // 10. Уведомление врачей
        notifyDoctorsOfDepartment(doctor, "Из вашего отделения удалена услуга: " + response.diseaseDep().name());

        return response;
    }

    // Вспомогательный метод для отправки события в аудит
    private <T> void sendMessageToAuditClient(T response, long organizationId, String userName, EventType eventType, String description) {
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        organizationId,
                        eventType,
                        UUID.randomUUID().toString(),
                        appName,
                        description,
                        userName,
                        response.toString(),
                        Status.SUCCESS
                )
        );
    }

    // Вспомогательный метод для уведомления всех врачей отделения
    private void notifyDoctorsOfDepartment(Doctor doctor, String message) {
        doctorBusinessService.getDoctorIdentitiesByDepartment(doctor.getDepartment().getDepartmentId())
                .forEach(d -> {
                    NotificationMessageDto dto = NotificationMessageDto.builder()
                            .userId(d.userId())
                            .message(message)
                            .service(appName)
                            .build();
                    kafkaNotificationProducer.sendNotification(dto);
                });

        log.debug("Уведомления отправлены врачам отделения ID={} с сообщением: {}",
                doctor.getDepartment().getDepartmentId(), message);
    }
}
