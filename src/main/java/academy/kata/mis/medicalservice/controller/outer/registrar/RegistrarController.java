package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAuthority('REGISTRAR')")
@RestController
@RequestMapping("/api/medical/registrar")
public class RegistrarController {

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
    public GetCurrentRegistrarInfoResp getCurrentRegistrarInfo(Long registrarId) {
        return null;
    }
}
