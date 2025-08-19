package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetAllSamplesByDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.SampleMapper;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Sample;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.*;
import academy.kata.mis.medicalservice.service.*;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

@Slf4j
@AuditClient
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@Validated
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor/sample")
public class DoctorSamplesController {
    private final DoctorService doctorService;
    private final SampleMapper sampleMapper;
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

    // todo Алексашкин
    /*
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
    public GetSampleByIdResp getSampleById(
            @RequestParam @Positive Long doctorId,
            @RequestParam @Positive Long sampleId,
            Principal principal) {
        log.debug("Получен запрос на шаблон id={} от доктора id={}", sampleId, doctorId);

        Doctor doctor = doctorService.findDoctorById(doctorId);
        log.debug("Доктор id={} найден: userId={}", doctorId, doctor.getUserId());

        UUID authUserId = UUID.fromString(principal.getName());
        if (!doctor.getUserId().equals(authUserId)) {
            log.warn("Доступ запрещен: пользователь {} не является доктором {}", authUserId, doctorId);
            throw new AuthException("Авторизованный пользователь не является указанным доктором");
        }

        GetEmployeeStatusDto statusDto = structureFeignClient.getEmployeeStatusByEmployeeId(doctor.getEmployeeId());
        if (statusDto == null || !EmployeeStatus.WORK.name().equals(statusDto.status())) {
            log.error("Недействительный статус для доктора id={} или статус отсутствует: status={}",
                    doctor.getEmployeeId(), statusDto != null ? statusDto.status() : "null");
            throw new EmployeeStatusException("Доктор не является действующим сотрудником или статус отсутствует");
        }
        log.debug("Статус доктора id={} подтверждён - {}", doctorId, EmployeeStatus.WORK.name());

        Sample sample = sampleService.findSampleById(sampleId);
        log.debug("Шаблон id={} найден, diseaseDepId={}", sampleId, sample.getDiseaseDep() != null ? sample.getDiseaseDep().getId() : "null");

        DiseaseDep diseaseDep = sample.getDiseaseDep();
        if (diseaseDep != null) {
            Department sampleDepartment = diseaseDep.getDepartment();
            long sampleDepId = sampleDepartment.getDepartmentId();
            long doctorDepId = doctor.getDepartment().getDepartmentId();
            if (sampleDepId != doctorDepId) {
                log.warn("Конфликт отделений: шаблон {} в dep {}, доктор в dep {}",
                        sampleId, sampleDepId, doctorDepId);
                throw new BusinessValidationException("Шаблон не принадлежит отделению доктора");
            }
            log.debug("Шаблон id={} и доктор id={} из одного отделения", sampleId, doctorId);
        }

        GetSampleByIdResp response = sampleMapper.getSampleByIdResponse(sample);
        log.info("Шаблон {} возвращён для доктора {}", sampleId, doctorId);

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