package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDiseaseDepByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DiseaseOrder;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BadRequestException;
import academy.kata.mis.medicalservice.service.DiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;
import java.util.UUID;

@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/doctor/disease/dep")
public class DoctorDiseaseDepController {

    private final DoctorService doctorService;
    private final DiseaseDepBusinessService doctorBusinessService;

    /* todo Александр Супхонидинов
     доктор получает открытые заболевания своего отделения с пагинацией, с сортировкой, с параметрами

     необходимо проверить что:
      - page >= 1
      - size >= 1
      - доктор существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
     параметры:
      - page - номер страницы (default = 1)
      - size - количество элементов на странице (default = 20)
      - diseaseName - паттерн входит в имя заболевания или игнорировать если не передан
      - identifier - идентификатор начинается с паттерна или игнорировать если не передан
      - order - сортировка (может быть несколько или дефолтная)
      - usableStatus - статус
     необходимо
      - модернизировать DiseaseOrder для использования если не сделано
      - вернуть все заболевания которые попадают в выборку
      - вернуть общее количество элементов для текущей выборки
     */
    @GetMapping("/disease")
    public GetDiseaseDepByParamResp getDiseaseDepByParam(@RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "20") int size,
                                                         long doctorId,
                                                         @RequestParam(required = false) String diseaseName,
                                                         @RequestParam(required = false) String identifier,
                                                         @RequestParam(required = false) List<DiseaseOrder> order,
                                                         @RequestParam(required = false) UsableStatus usableStatus,
                                                         Principal principal) {
        log.debug("Page: {} " +
                "Size: {}" +
                "DoctorId: {}" +
                "diseaseName: {}" +
                "identifier: {}" +
                "order: {} " +
                "usableStatus: {}", page, size, doctorId, diseaseName, identifier, order, usableStatus);
        validatePageAndSize(page, size);
        validateRequest(doctorId, principal);

        return doctorBusinessService.getDiseaseDepByParam(page, size, doctorId,
                diseaseName, identifier, order, usableStatus);
    }

    private void validatePageAndSize(int page, int size) {
        if (page < 1) {
            log.error("Invalid page number: {}", page);
            throw new BadRequestException("Page number must be greater than or equal to 1");
        }
        if (size < 1) {
            log.error("Invalid size number: {}", size);
            throw new BadRequestException("Size must be greater than or equal to 1");
        }
    }

    private void validateRequest(long doctorId, Principal principal) {
        String authenticatedId = principal.getName();
        Long doctorIdFromPrincipal = doctorService.getDoctorIdByUserId(UUID.fromString(authenticatedId));

        if (!doctorIdFromPrincipal.equals(doctorId)) {
            log.error("Validate access failed, because doctorId: {} is not equals authenticatedId: {}"
                    , doctorId, doctorIdFromPrincipal);
            throw new AuthException("Authentication failed");
        }
    }
}


