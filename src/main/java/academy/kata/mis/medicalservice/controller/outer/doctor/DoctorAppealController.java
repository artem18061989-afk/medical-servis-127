package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.*;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.DiseaseDepMapper;
import academy.kata.mis.medicalservice.mapper.PatientMapper;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.*;
import academy.kata.mis.medicalservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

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
    private final DoctorBusinessService doctorBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final PatientMapper patientMapper;
    private final DiseaseDepMapper diseaseDepMapper;

    @Value("${spring.application.name}")
    private String appName;

    /*
    Доктор получает информацию об обращениях пациента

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
            description = "Доктор получит информацию об обращениях пациента")
    public ResponseEntity<GetAppealsByPatientResp> getAppealsByPatient(
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(required = false) AppealStatus status,
            @RequestParam Long doctorId,
            @RequestParam Long patientId,
            Principal principal) {
        log.debug("[getAppealsByPatient request] size={}, page={}, status={}, doctorId={}, patientId={}, principal(name)={}",
                size, page, status, doctorId, patientId, principal.getName());
        if (size < 1 || page < 1) {
            log.debug("Invalid pagination parameters: size={}, page={}", size, page);
            throw new BadRequestException("Параметры пагинации должны быть положительными");
        }
        Doctor doctor = doctorService.findDoctorById(doctorId);
        if (doctor == null) {
            log.debug("Doctor with id {} not found", doctorId);
            throw new DoctorNotFoundException("Доктор с ID " + doctorId + " не найден");
        }
        UUID authUserId = UUID.fromString(principal.getName());
        if (!doctor.getUserId().equals(authUserId)) {
            log.debug("User {} is not doctor {}", authUserId, doctorId);
            throw new AuthException("Авторизованный пользователь не является указанным доктором");
        }
        GetEmployeeStatusDto statusDto = structureFeignClient
                .getEmployeeStatusByEmployeeId(doctor.getEmployeeId());
        if (statusDto == null) {
            log.debug("Doctor status not found for employeeId={}", doctor.getEmployeeId());
            throw new EmployeeStatusException("Статус доктора не найден");
        }
        if (!EmployeeStatus.WORK.name().equals(statusDto.status())) {
            log.debug("Doctor {} is not in WORK status", doctor.getEmployeeId());
            throw new BusinessValidationException("Доктор не является действующим сотрудником");
        }
        Patient patient = patientService.getByPatientIdWithOrgAndAppeals(patientId, null);
        if (patient == null) {
            log.debug("Patient with id {} not found", patientId);
            throw new NotFoundException("Пациент с ID " + patientId + " не найден");
        }
        Long doctorOrgId = doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId();
        Long patientOrgId = patient.getMedicalOrganization().getMedicalOrganizationId();
        if (!doctorOrgId.equals(patientOrgId)) {
            log.debug("Doctor {} and patient {} are from different organizations", doctorId, patientId);
            throw new BusinessValidationException("Пациент не принадлежит организации доктора");
        }
        GetAppealsByPatientResp response = doctorBusinessService.getAppealsByPatient(
                patientId, status, page, size);
        log.debug("[getAppealsByPatient RESPONSE] status=200, body={}", response);

        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор получил краткую информацию об обращениях пациента",
                        principal.getName(),
                        response.toString(),
                        Status.SUCCESS));
        return ResponseEntity.ok(response);
    }

    /*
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

    /* todo Мария Коваль
     доктор получает полную информацию об обращении пациента
     делаем задачу в 3 этапа и между каждым создаем МР и вливаем в дэв:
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
      - обращение существует
      - авторизованный пользователь является переданным доктором
      - доктор и пациент из обращения из одной организации
      - необходимо вернуть полную информацию об обращении пациента
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     */
    @GetMapping("/full-info")
    public GetAppealFullInfoResp getAppealFullInfo(@RequestParam Long appealId,
                                                   @RequestParam Long doctorId,
                                                   Principal principal) {
        Appeal appeal = appealService.getAppealById(appealId);
        if (appeal == null) {
            throw new AppealNotFoundException("Appeal not found");
        }
        Doctor doctor = doctorService.findDoctorById(doctorId);
        if (doctor == null) {
            throw new DoctorNotFoundException("Doctor not found");
        }
        if (checkDoctorMisMatch(doctor, principal)) {
            throw new EmployeeStatusException("Doctor has been mismatched");
        }
        Patient patient = appeal.getPatient();
        if (checkPatientMisMatch(patient, doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId())) {
            throw new EmployeeStatusException("Patient is not affiliated with the doctor's medical organization");
        }

        PatientShortDto patientShortDto = patientMapper.toPatientShortDto(patient, null);
        DiseaseDepShortDto diseaseDepShortDto = diseaseDepMapper.getDiseaseDepShortDto(appeal.getDiseaseDep());
        DoctorShortDto doctorShort = DoctorShortDto
                .builder()
                .doctorId(doctorId)
                .person(null)
                .position(null)
                .build();

        List<VisitFullDto> visitDtos = appeal.getVisits().stream()
                .map(visit -> {
                    List<MedicalServiceDepFullDto> serviceDtos = visit.getMedicalServicesDep().stream()
                            .map(service -> new MedicalServiceDepFullDto(
                                    service.getId(),
                                    service.getMedicalService().getMedicalServiceId(),
                                    service.getMedicalService().getName(),
                                    service.getMedicalService().getIdentifier(),
                                    null,
                                    service.getUsableStatus()
                            ))
                            .toList();

                    return new VisitFullDto(
                            visit.getId(),
                            visit.getVisitTime(),
                            doctorShort,
                            serviceDtos
                    );
                })
                .toList();

        return new GetAppealFullInfoResp(appealId, appeal.getStatus(), patientShortDto, diseaseDepShortDto, visitDtos);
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
