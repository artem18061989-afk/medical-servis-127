package academy.kata.mis.medicalservice.controller.outer.chief;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.request.chief.CreateOrUpdateDiseaseDepRequest;
import academy.kata.mis.medicalservice.kafka.producer.KafkaNotificationProducer;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.service.ChiefDiseaseDepBusinessService;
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

        // 1. Проверка существования доктора
        Doctor doctor = doctorService.findDoctorById(request.doctorId());
        if (doctor == null) {
            log.error("Доктор с id={} не найден", request.doctorId());
            throw new AuthException("Доктор не найден");
        }

        // 2. Проверка авторизованного пользователя
        if (!principal.getName().equals(doctor.getUserId().toString())) {
            log.error("Несовпадение doctorId={} и авторизованного пользователя user={}",
                    request.doctorId(), principal.getName());
            throw new AuthException("Доктор не совпадает с авторизованным пользователем");
        }

        // 3. Вызов бизнес-сервиса (создание/обновление заболевания)
        CreateDiseaseDepResp response = chiefDiseaseDepBusinessService.createOrUpdateDiseaseDep(
                doctor,
                request.diseaseId(),
                request.usableStatus()
        );

        // 4. Отправка события в аудит
        sendMessageToAuditClient(response,
                doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                principal.getName(),
                EventType.MANUAL,
                "Создание/обновление заболевания в отделении");

        // 5. Если заболевание ENABLE → уведомляем врачей отделения
        if (response.diseaseDep().usableStatus() == UsableStatus.ENABLE) {
            String msg = "В вашем отделении новая услуга: " + response.diseaseDep().name();
            notifyDoctorsOfDepartment(doctor, msg);
        }

        log.debug("Создание/обновление заболевания завершено успешно: {}", response);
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

        // 1. Проверка существования доктора
        Doctor doctor = doctorService.findDoctorById(doctorId);
        if (doctor == null) {
            log.error("Доктор с id={} не найден", doctorId);
            throw new AuthException("Доктор не найден");
        }

        // 2. Проверка авторизованного пользователя
        if (!principal.getName().equals(doctor.getUserId().toString())) {
            log.error("Несовпадение doctorId={} и авторизованного пользователя user={}",
                    doctorId, principal.getName());
            throw new AuthException("Доктор не совпадает с авторизованным пользователем");
        }

        // 3. Вызов бизнес-сервиса (удаление заболевания)
        DeleteDiseaseDepResp response = chiefDiseaseDepBusinessService.deleteDiseaseDep(
                doctor,
                diseaseDepId
        );

        // 4. Отправка события в аудит
        sendMessageToAuditClient(response,
                doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                principal.getName(),
                EventType.MANUAL,
                "Удаление заболевания из отделения");

        // 5. Уведомление врачей отделения
        String msg = "Из вашего отделения удалена услуга: " + response.diseaseDep().name();
        notifyDoctorsOfDepartment(doctor, msg);

        log.debug("Удаление заболевания завершено успешно: {}", response);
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

        log.info("Уведомления отправлены врачам отделения ID={} с сообщением: {}",
                doctor.getDepartment().getDepartmentId(), message);
    }
}
