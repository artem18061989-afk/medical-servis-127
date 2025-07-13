package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentDoctorInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetCurrentUserDoctorsResp;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.authentication.AuthException;
import academy.kata.mis.medicalservice.model.exception.doctor.DoctorNotFoundException;
import academy.kata.mis.medicalservice.model.exception.doctor.DoctorStatusException;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;

@Slf4j
@AuditClient
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor")
@Tag(name = "Doctor API", description = "API для докторов")
public class DoctorController {

    private final DoctorBusinessService doctorBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final StructureFeignClient structureFeignClient;
    private final DoctorService doctorService;

    @Value("${spring.application.name}")
    private String appName;

    /*
    текущий авторизованный пользователь получает информацию о докторах которыми он является

    необходимо:
     - вернуть всех докторов которыми является текущий авторизованный пользователь
     - вернуть только тех у которых в mis_structure_service у Employee статус сотрудников EmployeeStatus.WORK
     - отправить в аудит событие
     */

    @GetMapping("/by/user")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный пользователь получит информацию о том, какими докторами он является")
    public GetCurrentUserDoctorsResp getCurrentUserDoctors(Principal principal) {
        //логируем входные параметры
        log.debug("[getCurrentUserDoctors request] principal={}", principal);

        /*
        тут возможна валидация
         */

        //бизнес сервис выполняет основную бизнес задачу
        GetCurrentUserDoctorsResp response =
                doctorBusinessService.getCurrentUserDoctors(UUID.fromString(principal.getName()));

        //логируем респонс
        log.debug("[getCurrentUserDoctors] response={}", response);

        //отправляем запись в аудит
        long organizationId = response.organizations().get(0).organization().id();
        String userName = principal.getName();

        sendMessageToAuditClient(response, organizationId, userName);

        return response;
    }

    /* todo Михайлова Юлия
    доктор получает информацию о себе
    выполнить задачу в 2 этапа:
    1 этап:
    - не делать запросы в другие микросервисы
    - во все поля респонса которые наполняются из других микросервисов предать null
    - написать тесты
    2 этап:
    - добавить интеграцию с другими сервисами
    - полностью наполнить респонс
    - править тесты

    необходимо проверить что:
     - доктор существует
     - авторизованный пользователь является переданным доктором
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     */
    @GetMapping("/by/doctor")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный доктор получает информацию о себе, занимаемой позици, организации, здании и кабинете")
    public GetCurrentDoctorInfoResp getCurrentDoctorInfo(@RequestParam("doctor_id") Long doctorId) {
        log.debug("[getCurrentDoctorInfo request] doctorId={}", doctorId);
        Doctor doctor = doctorService.findDoctorById(doctorId);
        UUID principalUUID = UUID.fromString(SecurityContextHolder.getContext().getAuthentication().getName());

        if (doctorService.findDoctorById(doctorId) == null) {
            log.error("Doctor with employeeId = {} is not present in database.", doctorId);
            log.error("New DoctorNotFoundException was thrown.");
            throw new DoctorNotFoundException("Doctor is not present in database.");
        }

        UUID doctorsUUID = doctor.getUserId();
        String userName = doctorsUUID.toString();

        if (!principalUUID.equals(doctorsUUID)) {
            log.error("User {} is not authorized.", doctorsUUID);
            log.error("New AuthException was thrown.");
            throw new AuthException("Doctor is not authorized.");
        }

        GetEmployeeStatusDto getEmployeeStatusDto = structureFeignClient.getEmployeeStatusByEmployeeId(doctorId);

        if (!getEmployeeStatusDto.status().equals(EmployeeStatus.WORK.name())) {
            log.error("Doctor with employeeId {} has 'FIRED' status.", doctorId);
            log.error("New DoctorStatusException was thrown.");
            throw new DoctorStatusException("Doctor had been fired. Information about doctor is not accessible.");
        }

        GetCurrentDoctorInfoResp response = doctorBusinessService.getCurrentDoctorInfo(doctorId);
        log.debug("[getCurrentDoctorInfo] response={}", response);

        long organizationId = response.medicalOrganization().id();
        sendMessageToAuditClient(response, organizationId, userName);

        return  response;
    }

    private <T> void sendMessageToAuditClient(T response, long organizationId, String userName) {
        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        organizationId,
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор получил информацию о себе",
                        userName,
                        response.toString(),
                        Status.SUCCESS));
    }

}
