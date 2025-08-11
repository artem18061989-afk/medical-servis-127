package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetAllSamplesByDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.sample.SampleDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Sample;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.*;
import academy.kata.mis.medicalservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@AuditClient
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor/sample")
public class DoctorSamplesController {
    private final DoctorService doctorService;
    private final SampleBusinessService sampleBusinessService;
    private final SampleService sampleService;
    private final StructureFeignClient structureFeignClient;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    @Value("${spring.application.name}")
    private String appName;

    /*
     доктор получает все шаблоны для конкретного заболевания

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является этим доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - заболевание существует в справочнике отделения
      - заболевание в справочнике отделения и в общем справочнике имеет статус UsableStatus.ENABLE
      - заболевание находится в отделении где находится доктор
     необходимо:
      - вернуть шаблоны
     */
    public GetAllSamplesByDiseaseDepResp getAllSamplesByDiseaseDep(Long diseaseDepId, Long doctorId) {
        return null;
    }

    /* todo Алексашкин
     доктор получает конкретный шаблон для заболевания

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является этим доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - шаблон существует
      - шаблон находится в отделении где находится доктор
     необходимо:
      - вернуть шаблон
     */
    @GetMapping("/specific")
    @Operation(summary = "Получить информацию",
            description = "Доктор получит шаблон для конкретного заболевания")
    public GetSampleByIdResp getSampleById(@RequestParam Long doctorId,
                                           @RequestParam Long sampleId,
                                           Principal principal) {
        log.info("Ok. Получен запрос на шаблон id={} от доктора id={}", sampleId, doctorId);

// 1. Проверка существования доктора
        Doctor doctor = doctorService.findDoctorById(doctorId);
        log.debug("Доктор id={} найден: userId={}", doctorId, doctor.getUserId());
        // ошибку бросает doctorService

// 2. Проверка авторизованного пользователя
        UUID authUserId = UUID.fromString(principal.getName());
        if (!doctor.getUserId().equals(authUserId)) {
            log.warn("Доступ запрещен: пользователь {} не является доктором {}", authUserId, doctorId);
            throw new AuthException("Авторизованный пользователь не является указанным доктором");
        }

// 3. Проверка должности и статуса сотрудника через feign в structure-service
        GetEmployeeStatusDto statusDto = structureFeignClient
                .getEmployeeStatusByEmployeeId(doctor.getEmployeeId());
        if (statusDto == null) {
            log.warn("Отсутствует статус для employeeId={}", doctor.getEmployeeId());
            throw new EmployeeStatusException("Статус доктора не найден");
        }
        if (!EmployeeStatus.WORK.name().equals(statusDto.status())) {
            log.warn("Доктор id={} не имеет статус {}", doctor.getEmployeeId(), EmployeeStatus.WORK.name());
            throw new BusinessValidationException("Доктор не является действующим сотрудником");
        }
        log.debug("Ok. Статус доктора id={} подтверждён - {}", doctorId, EmployeeStatus.WORK.name());
        // ошибку бросает doctorService

// 4. Проверка существования шаблона (метод в репозитории реализован так, что загружает не только сам Sample, но и
// связанные с ним сущности (для дальнейшей реализации метода):
// diseaseDep.disease (заболевание из справочника) и medicalServicesDep.medicalService (мед.услуги из справочника)
        Sample sample = sampleService.findSampleById(sampleId);
        log.debug("Ok. Шаблон id={} найден, diseaseDepId={}", sampleId, sample.getDiseaseDep().getId());
        // ошибку бросает sampleService

// 5. Проверка статуса видимости заболевания для врачей (в общем справочнике и справочнике отделения)
        if (sample.getDiseaseDep().getUsableStatus() != UsableStatus.ENABLE || // справочник отделения
                sample.getDiseaseDep().getDisease().getUsableStatus() != UsableStatus.ENABLE) { // общий справочник
            log.warn("Заболевание в шаблоне {} недоступно (diseaseDep status={}, disease status={})",
                    sampleId,
                    sample.getDiseaseDep().getUsableStatus(),
                    sample.getDiseaseDep().getDisease().getUsableStatus());
            throw new BusinessValidationException("Заболевание в шаблоне недоступно");
        }
        log.debug("Ok. Статус заболевания {} на всех уровнях", UsableStatus.ENABLE);

// 6. Проверка через department, что шаблон привязан к отделению авторизованного доктора
        long sampleDepId = sample.getDiseaseDep().getDepartment().getDepartmentId();
        long doctorDepId = doctor.getDepartment().getDepartmentId();
        if (sampleDepId != doctorDepId) {
            log.warn("Конфликт отделений: шаблон {} в dep {}, доктор в dep {}",
                    sampleId, sampleDepId, doctorDepId);
            throw new BusinessValidationException("Шаблон не принадлежит отделению доктора");
        }
        log.debug("Ok. Шаблон id={} и доктор id={} из одного отделения", sampleId, doctorId);

// 7. Сборка DTO ответа с полным преобразованием с учетом всех связей
        GetSampleByIdResp response = sampleBusinessService.getSampleByIdResponse(sampleId, doctorId);

        log.info("Ok. Шаблон {} возвращён для доктора {}", sampleId, doctorId);
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                        EventType.SYSTEM,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор получил шаблон для заболевания",
                        principal.getName(),
                        response.toString(),
                        Status.SUCCESS));
        return response;
    }
}