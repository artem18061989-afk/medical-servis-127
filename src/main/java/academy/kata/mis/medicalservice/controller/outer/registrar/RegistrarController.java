package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;
import academy.kata.mis.medicalservice.service.RegistrarBuisinesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

//@PreAuthorize("hasAuthority('REGISTRAR')")
@Slf4j
@PreAuthorize("hasAuthority('REGISTRAR')")
@RestController
@RequestMapping("/api/medical/registrar")
@RequiredArgsConstructor
@AuditClient
@Tag(name = "Registrar API", description = "API для регистраторов")
public class RegistrarController {
    private final RegistrarBuisinesService registrarService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    @Value("${spring.application.name}")
    private String appName;

    /*
    текущий авторизованный пользователь получает информацию о медрегистраторах которыми он является

    необходимо:
     - вернуть всех медрегистраторов которыми является текущий авторизованный пользователь
     - вернуть только тех у которых в mis_structure_service у Employee статус сотрудников EmployeeStatus.WORK
     */
    @GetMapping("/by/user")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный пользователь получит информацию о том, "
                    + "какими мед-регистраторами со статусом WORK он является")
    public GetCurrentUserRegistrarsResp getCurrentUserRegistrars(Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        GetCurrentUserRegistrarsResp response = registrarService.getActiveRegistrars(userId);
        log.debug("[getCurrentUserRegistrars request] principal={}", principal);
        log.debug("[getCurrentUserRegistrars] response={}", response);

        if (!response.organizations().isEmpty()) {
            kafkaAuditMessageClient.sendMessage(
                    kafkaAuditMessageClient.createAuditMessageDto(
                            response.organizations().get(0).organization().id(),
                            EventType.MANUAL,
                            UUID.randomUUID().toString(),
                            appName,
                            "Регистратор получил информацию о себе",
                            principal.getName(),
                            response.toString(),
                            Status.SUCCESS));
        } else {
            log.warn("Пользователь {} не имеет активных регистраторов", userId);
        }

        return response;
    }

    /* todo Даниил Дудко
    медрегистратор получает информацию о себе

    необходимо проверить что:
     - медрегистратор существует
     - авторизованный пользователь является переданным медрегистратором
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     */
    public GetCurrentRegistrarInfoResp getCurrentRegistrarInfo(Long registrarId) {
        return null;
    }
}
