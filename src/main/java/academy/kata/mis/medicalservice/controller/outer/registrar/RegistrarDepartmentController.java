package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.service.DepartmentBusinessService;
import academy.kata.mis.medicalservice.service.OrganizationBusinessService;
import academy.kata.mis.medicalservice.service.RegistrarService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AuditClient
@PreAuthorize("hasAuthority('REGISTRAR')")
@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/medical/registrar/department")
public class RegistrarDepartmentController {

    private final RegistrarService registrarService;

    private final DepartmentBusinessService departmentBusinessService;

    private final OrganizationBusinessService organizationBusinessService;

    private final KafkaAuditMessageClient kafkaAuditMessageClient;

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
    public GetDepartmentsResp getDepartments(@RequestParam Long registrarId) {
        log.debug("[getDepartments] registrarId={}", registrarId);

        Registrar registrar = registrarService.getRegistrarByEmployeeIdWithMedAndDep(registrarId);
        GetDepartmentsResp response = departmentBusinessService.getAllDepartments(registrar);

        log.debug("[getDepartments] response={}", response);

        kafkaAuditMessageClient.sendMessage(kafkaAuditMessageClient.createAuditMessageDto(
                organizationBusinessService.getOrganizationDtoByRegistrar(registrar).id(),
                EventType.MANUAL,
                "getDepartmentsRequestId",
                applicationName,
                "Регистратор получил список отделов",
                "employeeId=" + registrar.getEmployeeId(),
                response.toString(),
                Status.SUCCESS));

        return response;
    }
}
