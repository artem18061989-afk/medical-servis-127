package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.doctor.*;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.PatientNotFoundException;
import academy.kata.mis.medicalservice.service.AppealBusinessService;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.PatientBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

//@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@Slf4j
@AuditClient
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor/appeal")
public class DoctorAppealController {

    private final AppealBusinessService appealBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final DoctorBusinessService doctorBusinessService;
    private final PatientBusinessService patientBusinessService;

    /* todo Димитрий Алексашкин
    Доктор получает информацию об обращениях пациента
    выполнить задачу в 2 этапа
    1 этап:
    - вернуть обращения без пагинации
    - написать тесты
    2 этап:
    - прикрутить пагинацию
    - править тесты

     необходимо проверить:
      - доктор существует
      - пациент существует
      - авторизованный пользователь является переданным доктором
      - доктор и пациент из одной организации
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK - для второго этапа
      - count и page >= 1 - для второго этапа
     для второго этапа -> параметры:
      - count - по дефолту 20
      - page - по дефолту 1
     необходимо
      - вернуть краткую информацию о всех обращениях пациента с переданным статусом; II - с пагинацией
     */
    public GetAppealsByPatientResp getAppealsByPatient(int size,
                                                       int page,
                                                       AppealStatus status,
                                                       Long doctorId,
                                                       Long patientId) {
        return null;
    }

    /* todo Евгений Куракин
     доктор получает информацию о обращении пациента

     необходимо проверить:
      - доктор существует
      - пациент существует
      - обращение существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
      - доктор и пациент из одной организации
      - обращение принадлежит пациенту
     необходимо
      - вернуть информацию об обращении пациента
     */
    @GetMapping("/info")
    public GetAppealInfoResp getAppealInfo(@RequestParam Long appealId,
                                           @RequestParam Long doctorId,
                                           @RequestParam Long patientId) {
        log.debug("[getDoctorByEmployeeId request] employeeId={}", doctorId);
        Doctor doctorByEmployeeId = doctorBusinessService.getDoctorByEmployeeId(doctorId);
        if (checkDoctorMisMatch(doctorByEmployeeId)) {
            log.info("doctor does not exist || UUID does not match");
            throw new AuthException("doctor does not exist || UUID does not match");
        }

        log.debug("[getPatientByPersonId request] personId={}", patientId);
        Patient patientByPersonId = patientBusinessService.getPatientByPersonIdAndAppealId(patientId,appealId);
        if (checkPatientMisMatch(patientByPersonId,
                doctorByEmployeeId.getDepartment().getMedicalOrganization().getMedicalOrganizationId())) {
            log.info("patient with id {} not found", patientId);
            throw new PatientNotFoundException("patient with id " + patientId + " not found");
        }

        log.debug("[getAppealById request] id={}", appealId);
        Appeal appealById = appealBusinessService.getAppealById(appealId);
        if (checkAppealMisMatch(appealById, patientByPersonId.getAppeals())) {
            log.info("appeal with id {} not found", appealId);
            throw new AppealNotFoundException("appeal with id " + appealId + " not found");
        }

        log.debug("[getAppealInfo request] to get appeal info - appealId: {}, doctorId: {}, patientId: {}",
                appealId, doctorId, patientId);

        GetAppealInfoResp response = appealBusinessService.getAppealInfo(doctorByEmployeeId, patientByPersonId, appealById);

        log.debug("[getAppealInfo response] response: {}", response);

        return response;
    }

    private boolean checkAppealMisMatch(Appeal appealById, Set<Appeal> appeals) {
        return appealById == null || !appeals.contains(appealById);
    }

    private boolean checkPatientMisMatch(Patient patientByPersonId, long medicalOrganizationId) {
        return patientByPersonId == null ||
                medicalOrganizationId != patientByPersonId.getMedicalOrganization().getMedicalOrganizationId();
    }

    private boolean checkDoctorMisMatch(Doctor doctorByEmployeeId) {
        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUserId = (UUID) authentication.getPrincipal();
        return doctorByEmployeeId == null || !doctorByEmployeeId.getUserId().equals(authUserId);
    }

    /*
     доктор получает полную информацию об обращении пациента
     делаем задачу в 3 этапа:
     1 этап
     - не делаем запросы в другие микросервисы. Если чего то нет в текущем сервисе - сэтим null в респонс
     - покрываем тестами
     2 этап
     - далаем запросы в другие сервисы и возвращаем полный респонс
     - правим тесты
     3 этап
     - добавляем в принимаемые параметры булеан флаг
       если true то:
       - в report-service формируем pdf документ
       - сохраняем документ в file-api-service
       - отправляем доктору уведомление через notification-service с ссылкой для скачивания

     необходимо проверить:
      - доктор существует
      - пациент существует
      - обращение существует
      - авторизованный пользователь является переданным доктором
      - доктор и пациент из одной организации
      - обращение принадлежит пациенту
      - необходимо вернуть полную информацию об обращении пациента
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     */
    public GetAppealFullInfoResp getAppealFullInfo(Long appealId,
                                                   Long doctorId,
                                                   Long patientId) {
        return null;
    }

    /*
     доктор создает обращение по заболеванию пациенту

     необходимо проверить:
      - доктор существует
      - пациент и доктор разные люди (персоны)
      - пациент существует
      - заболевание существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - заболевание видимо для доктора
      - авторизованный пользователь является переданным доктором
      - доктор и пациент из одной организации
      - доктор и заболевание из одного отделения
     необходимо
      - создать обращение для пациента
      - создать посещение в этом обращении с переданным доктором
      - отправить пациенту сообщение на почту что ему начато лечение у переданного доктора в отделении доктора - через кафку в мессадж сервис
      (уважаемый такой-то вы начали лечение в таком-то отделении у такого-то доктора) - почту взять из персон сервиса пациента
      - отправить событие в аудит
     */
    public CreateAppealForPatientResp createAppealForPatient(Long doctorId,
                                                             Long patientId,
                                                             Long diseaseDepId) {
        return null;
    }


    /*
     доктор удаляет обращение

     необходимо проверить:
      - доктор существует
      - обращение существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
      - доктор и обращение из одной организации
      - в обращении нет ни одного посещения
     необходимо
      - удалить пустое обращение
      - отправить событие в аудит
     */
    public DeleteAppealResp deleteAppeal(Long doctorId,
                                         Long appealId) {
        return null;
    }
}
