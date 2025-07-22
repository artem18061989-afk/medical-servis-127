package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.model.exception.RegistrarStatusException;
import academy.kata.mis.medicalservice.service.RegistrarBusinessService;
import academy.kata.mis.medicalservice.service.RegistrarService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.UUID;

//@PreAuthorize("hasAuthority('REGISTRAR')")
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/registrar")
public class RegistrarController {
    private final RegistrarBusinessService registrarBusinessService;
    private final RegistrarService registrarService;

    /* todo Кутманбек Рыскулов
    текущий авторизованный пользователь получает информацию о медрегистраторах которыми он является

    необходимо:
     - вернуть всех медрегистраторов которыми является текущий авторизованный пользователь
     - вернуть только тех у которых в mis_structure_service у Employee статус сотрудников EmployeeStatus.WORK
     */
    public GetCurrentUserRegistrarsResp getCurrentUserRegistrars() {
        return null;
    }

    /* todo Даниил Дудко
    медрегистратор получает информацию о себе

    необходимо проверить что:
     - медрегистратор существует
     - авторизованный пользователь является переданным медрегистратором
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      */
    @GetMapping("/info/{registrarId}")
    @Operation(summary = "Получить информацию",
            description = "Авторизованный регистратор получает информацию о себе, занимаемой позици, организации, департаменте")

    public GetCurrentRegistrarInfoResp getCurrentRegistrarInfo(@PathVariable Long registrarId, Principal principal) {
        log.debug("[getCurrentUserRegistrar request] principal={}", principal);

        validate(registrarId, principal);

        return registrarBusinessService.getCurrentRegistrarInfoResp(registrarId, principal);
    }

    void validate(Long registrarId, Principal principal) {
        // 1- медрегистратор существует
        if (!registrarService.existsByEmployeeId(registrarId)) {
            log.error("Registrar {} is not authorized. Principal UUID = {}", registrarId, principal);
            throw new NotFoundException("Registrar with ID " + registrarId + " doesn't exist.");
        }
        // 2- авторизованный пользователь является переданным медрегистратором
        Registrar registrar = registrarService.findByEmployeeId(registrarId);
        UUID uuid = UUID.fromString(principal.getName());
        if (!registrar.getUserId().equals(uuid)) {
            log.error("User with ID {} is not authenticated as a registrar", registrarId);
            throw new AuthException("Current user is not registrar");
        }
        // 3- в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
        String status = registrarService.getEmployeeStatusByEmployeeIds(registrarId).get(0).status();
        if (!EmployeeStatus.WORK.toString().equals(status)) {
            log.error("Registrar with ID {} is not have statusWork", registrarId);
            throw new RegistrarStatusException("The registrar is not in the WORK status.");
        }
    }


}
