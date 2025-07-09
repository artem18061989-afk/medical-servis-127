package academy.kata.mis.medicalservice.controller.outer.registrar;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAuthority('REGISTRAR')")
@RestController
@RequestMapping("/api/medical/registrar/department")
public class RegistrarDepartmentController {

    /* todo Сергей Кирющенко
        медрегисратор получает отделенеия своей организации

        необходимо проверить что:
         - медрегисратор существует
         - авторизованный пользователь является переданным медрегисратор
         - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
         - аотправит запрос в аудит
         */
    public GetDepartmentsResp getDepartments(Long registrarId) {
        return null;
    }
}
