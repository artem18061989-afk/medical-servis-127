package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.*;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortDto;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@AuditClient
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor/appeal")
public class DoctorAppealController {
    private final AppealService appealService;
    private final DoctorService doctorService;
    private final PatientService patientService;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final AppealBusinessService appealBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    @Value("${spring.application.name}")
    private String appName;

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
    @GetMapping("/patient")
    @Operation(summary = "Получить информацию",
            description = "Доктор получит информацию об обращении пациента")
    public ResponseEntity<GetAppealsByPatientResp> getAppealsByPatient(
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) AppealStatus status,
            @RequestParam Long doctorId,
            @RequestParam Long patientId,
            Principal principal) {
        //логируем входные параметры
        try {
            log.debug("[getAppealsByPatient request] size={}, page={}, status={}, doctorId={}, patientId={}, principal(name)={}",
                    size, page, status, doctorId, patientId, principal.getName());

            if (size < 1 || page < 1) {
                throw new IllegalArgumentException("Параметры пагинации должны быть положительными");
            }
            // 1. Проверка существования доктора
            Doctor doctor = checkDoctorIsExist(doctorId);
            // 2. Проверка существования пациента
            Patient patient = checkPatientIsExist(patientId);
            // 3. Авторизованный пользователь является переданным доктором
            validateUserIsDoctor(principal, doctor);
            // 4. Доктор и пациент из одной организации
            validateSameOrganization(doctor, patient);
            // 5. проверяю, что в mis_structure_service статус доктора WORK
            checkDoctorStatus(doctor.getEmployeeId());
            // 6. Получение информации об обращениях с пагинацией
            Page<Appeal> appealsPage = getAppealsPage(patientId, status, page, size);
            // 7. Формирование ответа
            GetAppealsByPatientResp response = buildResponse(appealsPage);
            ResponseEntity<GetAppealsByPatientResp> responseEntity = ResponseEntity.ok(response);
            // 8. Логирование ответа
            log.debug("[getAppealsByPatient RESPONSE] status={}, body={}",
                    responseEntity.getStatusCode(),
                    response);

            //9. Отправляю запись в аудит
            kafkaAuditMessageClient.sendMessage(
                    kafkaAuditMessageClient.createAuditMessageDto(
                            doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                            EventType.MANUAL,
                            UUID.randomUUID().toString(),
                            appName,
                            "Доктор получил информацию об обращениях пациента",
                            principal.getName(),
                            response.toString(),
                            Status.SUCCESS));

            return responseEntity;
        } catch (IllegalArgumentException e) {
            log.error("Ошибка валидации параметров: {}", e.getMessage());
            throw e;
        } catch (AccessDeniedException e) {
            log.error("Ошибка доступа: {}", e.getMessage());
            throw e;
        } catch (IllegalStateException e) {
            log.error("Ошибка статуса доктора: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Неизвестная ошибка при обработке запроса: {}", e.getMessage());
            throw new RuntimeException("Произошла ошибка при обработке запроса", e);
        }
    }

    // ----------------------- МЕТОДЫ ------------------------------ //

    private Doctor checkDoctorIsExist(Long doctorId) {
        try {
            return doctorService.findDoctorByEmployeeId(doctorId)
                    .orElseThrow(() -> new IllegalArgumentException("Доктор с ID " + doctorId + " не существует"));
        } catch (Exception e) {
            log.error("Ошибка при проверке существования доктора: {}", e.getMessage());
            throw e;
        }
    }

    private Patient checkPatientIsExist(Long patientId) {
        try {
            return patientService.findPatientById(patientId)
                    .orElseThrow(() -> new IllegalArgumentException("Пациент с ID " + patientId + " не существует"));
        } catch (Exception e) {
            log.error("Ошибка при проверке существования пациента: {}", e.getMessage());
            throw e;
        }
    }

    private void validateUserIsDoctor(Principal principal, Doctor doctor) {
        try {
            UUID currentUserId = UUID.fromString(principal.getName());
            if (!currentUserId.equals(doctor.getUserId())) {
                throw new AccessDeniedException("Авторизованный пользователь не является указанным доктором");
            }
        } catch (Exception e) {
            log.error("Ошибка при проверке соответствия пользователя и доктора: {}", e.getMessage());
            throw e;
        }
    }

    private void validateSameOrganization(Doctor doctor, Patient patient) {
        try {
            Long doctorOrganizationId = doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId();
            Long patientOrganizationId = patient.getMedicalOrganization().getMedicalOrganizationId();
            if (!doctorOrganizationId.equals(patientOrganizationId)) {
                throw new IllegalArgumentException(
                        String.format("Доктор и пациент должны быть из одной организации. Доктор из: %d, Пациент из: %d",
                                doctorOrganizationId, patientOrganizationId));
            }
        } catch (Exception e) {
            log.error("Ошибка при проверке принадлежности к одной организации: {}", e.getMessage());
            throw e;
        }
    }

    private void checkDoctorStatus(Long employeeId) {
        try {
            List<GetEmployeeStatusDto> statuses = structureFeignClient
                    .getEmployeeStatusByEmployeeIds(Set.of(employeeId));
            if (statuses.isEmpty() ||
                    !EmployeeStatus.WORK.name().equals(statuses.get(0).status())) {
                throw new IllegalStateException("Доктор не является сотрудником");
            }
        } catch (Exception e) {
            log.error("Ошибка при проверке статуса доктора: {}", e.getMessage());
            throw e;
        }
    }

    private Page<Appeal> getAppealsPage(Long patientId, AppealStatus status, int page, int size) {
        try {
            return appealService.findByPatientPersonIdAndStatus(
                    patientId,
                    status,
                    PageRequest.of(page - 1, size)
            );
        } catch (Exception e) {
            log.error("Ошибка при получении списка обращений: {}", e.getMessage());
            throw e;
        }
    }

    private GetAppealsByPatientResp buildResponse(Page<Appeal> appealsPage) {
        try {
            List<AppealShortDto> appealDtos = appealsPage.getContent().stream()
                    .map(this::convertAppealToDto)
                    .collect(Collectors.toList());
            long totalSize = appealsPage.getTotalElements(); // для пагинации
            return new GetAppealsByPatientResp(totalSize, appealDtos);
        } catch (Exception e) {
            log.error("Ошибка при формировании ответа: {}", e.getMessage());
            throw e;
        }
    }

    // ----------------------- Маперы DTO ------------------------------ //

    public AppealShortDto convertAppealToDto(Appeal appeal) {
        try {
            if (appeal == null) {
                return null;
            }
            return AppealShortDto.builder()
                    .appealId(appeal.getId())
                    .firstVisit(appeal.getCreateDate())
                    .status(appeal.getStatus())
                    .disease(mapDiseaseDepToShortDto(appeal.getDiseaseDep()))
                    .build();
        } catch (Exception e) {
            log.error("Ошибка при конвертации обращения в DTO: {}", e.getMessage());
            throw e;
        }
    }

    private DiseaseDepShortDto mapDiseaseDepToShortDto(DiseaseDep diseaseDep) {
        try {
            if (diseaseDep == null) {
                return null;
            }
            return DiseaseDepShortDto.builder()
                    .diseaseDepId(diseaseDep.getId())
                    .diseaseId(diseaseDep.getDisease() != null ? diseaseDep.getDisease().getDiseaseId() : 0L)
                    .name(diseaseDep.getDisease() != null ? diseaseDep.getDisease().getName() : null)
                    .identifier(diseaseDep.getDisease() != null ? diseaseDep.getDisease().getIdentifier() : null)
                    .build();
        } catch (Exception e) {
            log.error("Ошибка при конвертации диагноза в DTO: {}", e.getMessage());
            throw e;
        }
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
                                       @RequestParam Long patientId,
                                       Principal principal) {
    log.debug("[getAppealInfo request] with params: appealId={},doctorId={},patientId={}", appealId, doctorId, patientId);
    Doctor doctor = doctorService.getDoctorByEmployeeIdWithMedOrg(doctorId);
    if (checkDoctorMisMatch(doctor, principal)) {
        log.debug("doctor with id: {} has been mismatched", doctorId);
        throw new AuthException("doctor with id " + doctorId + " has been mismatched");
    }
    Patient patient = patientService.getByPatientIdWithOrgAndAppeals(patientId, appealId);
    if (checkPatientMisMatch(patient,
            doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId())) {
        log.debug("patient with id {} not found", patientId);
        throw new NotFoundException("patient with id " + patientId + " not found");
    }
    Appeal appeal = appealService.getAppealById(appealId);
    if (checkAppealMisMatch(appeal, patient.getAppeals())) {
        log.debug("appeal with id {} not found or patient does not have this appeal", appealId);
        throw new AppealNotFoundException("appeal with id " + appealId + " not found or patient does not have this appeal");
    }
    GetEmployeeStatusAndPositionShortDtoResp statusAndPositionShortDtoResp =
            structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId);
    if (statusAndPositionShortDtoResp.status().equals(EmployeeStatus.FIRED)) {
        log.debug("doctor with {} is FIRED", doctorId);
        throw new BusinessValidationException("doctor with " + doctorId + " is FIRED");
    }
    Set<Long> personIds = Set.of(doctor.getPersonId(), patientId);
    List<PersonShortDto> personShorts = personFeignClient.getPersonShortDtos(personIds);
    GetAppealInfoResp response = appealBusinessService.getAppealInfo(
            doctor,
            patient,
            appeal,
            personShorts,
            statusAndPositionShortDtoResp);
    log.debug("[getAppealInfo response] response: {}", response);
    return response;
}

private boolean checkAppealMisMatch(Appeal appeal, Set<Appeal> appeals) {
    return appeal == null || !appeals.contains(appeal);
}

private boolean checkPatientMisMatch(Patient patient, long medicalOrganizationId) {
    return patient == null ||
            medicalOrganizationId != patient.getMedicalOrganization().getMedicalOrganizationId();
}

private boolean checkDoctorMisMatch(Doctor doctor, Principal principal) {
    UUID authUserId = UUID.fromString(principal.getName());
    return doctor == null || !doctor.getUserId().equals(authUserId);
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
