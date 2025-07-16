package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.RegistrarAccessException;
import academy.kata.mis.medicalservice.model.exception.RegistrarNotFoundException;
import academy.kata.mis.medicalservice.service.DepartmentBusinessService;
import academy.kata.mis.medicalservice.service.RegistrarService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.security.Principal;
import java.util.Set;
import java.util.UUID;

@AuditClient
@PreAuthorize("hasAuthority('REGISTRAR')")
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/medical/registrar/department")
@Tag(name = "Registrar Department API",
        description = "API для работы регистраторов с отделами медорганизации")
public class RegistrarDepartmentController {

    private final RegistrarService registrarService;

    private final DepartmentBusinessService departmentBusinessService;

    private final KafkaAuditMessageClient kafkaAuditMessageClient;

    private final StructureFeignClient structureFeignClient;

    @Value("${spring.application.name}")
    private String applicationName;

    /* todo Сергей Кирющенко
            медрегисратор получает отделенеия своей организации

            необходимо проверить что:
             - медрегисратор существует
             - авторизованный пользователь является переданным медрегисратор
             - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
             - аотправит запрос в аудит
             */
    @GetMapping("/all/departments")
    @Operation(
            summary = "Получить список отделов медицинской организации регистратора",
            description = "Регистратор может получить список всех отделений своей медицинской организации. " +
                    "Доступ разрешён только авторизованному пользователю с ролью REGISTRAR, " +
                    "и только если указанный регистратор существует и находится на рабочем месте (статус WORK).",
            parameters = {
                    @Parameter(
                            name = "registrarId",
                            description = "Идентификатор регистратора, для которого запрашиваются отделения",
                            example = "1001",
                            required = true
                    )
            },
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Успешное получение списка отделений",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = GetDepartmentsResp.class),
                                    examples = @ExampleObject(
                                            value = """
                                                    {
                                                      "departments": [
                                                        {
                                                          "id": 10,
                                                          "name": "Cardiology"
                                                        },
                                                        {
                                                          "id": 11,
                                                          "name": "Neurology"
                                                        }
                                                      ]
                                                    }
                                                    """
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "403",
                            description = "Доступ запрещён: пользователь не является регистратором, " +
                                    "или регистратор уволен, или не принадлежит текущему пользователю",
                            content = @Content
                    )
            },
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public GetDepartmentsResp getDepartments(@RequestParam Long registrarId, Principal principal) {
        log.debug("[getDepartments] registrarId={}", registrarId);
        Registrar registrar = registrarService.getRegistrarByEmployeeIdWithMedAndDep(registrarId)
                .orElseThrow(() -> {
                    log.error("Registrar with id={} not found!", registrarId);
                    return new RegistrarNotFoundException("Registrar not found!");
                });
        UUID userId = UUID.fromString(principal.getName());
        if (!registrar.getUserId().equals(userId)) {
            log.error("The user with id {} does not have access to the registrar's data with id {}!",
                    registrar.getUserId(), registrar.getEmployeeId());
            throw new RegistrarAccessException("Access not allowed!");
        }
        boolean isRegistratorWork = structureFeignClient.getEmployeeStatusByEmployeeIds(
                        Set.of(registrar.getEmployeeId()))
                .stream()
                .anyMatch(elem -> EmployeeStatus.WORK.name().equals(elem.status()));
        if (!isRegistratorWork) {
            log.error("Registrar with id {} was fired!", registrar.getEmployeeId());
            throw new RegistrarAccessException("Registrar was fired!");
        }

        GetDepartmentsResp response = departmentBusinessService.getDepartments(registrar);
        log.debug("[getDepartments] response={}", response);

        OrganizationDto organizationDto = structureFeignClient.getOrganizationById(registrar
                .getMedicalOrganization()
                .getMedicalOrganizationId());
        kafkaAuditMessageClient.sendMessage(kafkaAuditMessageClient.createAuditMessageDto(
                organizationDto.id(),
                EventType.MANUAL,
                UUID.randomUUID().toString(),
                applicationName,
                "Регистратор получил список отделов",
                "userId=" + registrar.getUserId(),
                response.toString(),
                Status.SUCCESS));

        return response;
    }
}

