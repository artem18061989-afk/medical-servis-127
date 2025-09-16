package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorTalonsByParamResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.ParamException;
import academy.kata.mis.medicalservice.model.exception.TalonOwnershipException;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.TalonBusinessService;
import academy.kata.mis.medicalservice.service.TalonService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/talon")
@RequiredArgsConstructor
public class DoctorTalonController {
    private final DoctorService doctorService;
    private final DoctorBusinessService doctorBusinessService;
    private final StructureFeignClient structureFeignClient;
    private final TalonBusinessService talonBusinessService;
    private final TalonService talonService;

    @Value("${doctor.talon.visibility.days}")
    private int doctorsTalonVisibilityDays;

    /* todo Евгений Куракин


    /*
     доктор получает свои талоны на сегодня

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является переданным доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     необходимо:
      - вернуть все талоны доктора на сегодняшний день отсортированные по времени приема
     */
    @GetMapping("/current-day")
    public GetDoctorCurrentDayTalonsResp getDoctorCurrentDayTalons(@RequestParam Long doctorId, Principal principal) {
        LocalDate now = LocalDate.now();
        Doctor doctor = doctorService.findDoctorById(doctorId);
        if (checkDoctorMisMatch(doctor, principal)) {
            log.debug("doctor with id {} have wrong authentification", doctorId);
            throw new AuthException("doctor with id " + doctorId + " have wrong authentification");
        }
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition =
                structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId);
        if (statusAndPosition.status().equals(EmployeeStatus.FIRED)) {
            log.debug("doctor with id: {} is fired", doctorId);
            throw new BusinessValidationException("doctor with id: " + doctorId + " is fired");
        }
        GetDoctorCurrentDayTalonsResp doctorCurrentDayTalonsResp =
                doctorBusinessService.getDoctorCurrentDayTalonsResp(doctor, now, statusAndPosition.positionShortDto());
        log.debug("getDoctorCurrentDayTalons result: {}", doctorCurrentDayTalonsResp);
        return doctorCurrentDayTalonsResp;
    }

    private boolean checkDoctorMisMatch(Doctor doctor, Principal principal) {
        UUID uuid = UUID.fromString(principal.getName());
        return !doctor.getUserId().equals(uuid);
    }

    /* todo Алла Ищенко
    доктор получает свои талоны по параметрам

    необходимо проверить:
     - size >= 1
     - page >= 1
     - доктор существует
     - авторизованный пользователь является переданным доктором
     - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
    параметры:
     - page - номер страницы (default = 1)
     - size - количество элементов на странице (дни) (default = 3)
     - dateStart - дата начала поиска (если не передана то используем старт сегодня)
     - dateEnd - дата окончания поиска (если не передана то использовать максимальную область видимости доктора)
     - order - сортировка (дефолтная если не предеана)
    необходимо
     - создать параметр проперти - максимальной области дней видимости доктора (если нет) со значением 14
     - вернуть все дни доктора с талонами в которых есть хотя бы один талон с пагинацией дней в переданном диапазоне дней
     - вернуть общее количество элементов для текущих параметров
     */

    @GetMapping("/getDoctorTalonsByParam")
    @Operation(summary = " Доктор получает свои талоны по параметрам",
            description = " Доктор получает свои талоны по параметрам, в которых есть хотя бы один талон с пагинацией дней в переданном диапазоне дней")
    public GetDoctorTalonsByParamResp getDoctorTalonsByParam(@RequestParam Long doctorId,
                                                             @RequestParam(defaultValue = "3") @Min(3L)  int size,
                                                             @RequestParam(defaultValue = "1") @Min(1L)  int page,
                                                             @RequestParam(defaultValue = "#{T(java.time.LocalDateTime).now()}") LocalDateTime dateStart,
                                                             @RequestParam(required = false)  LocalDateTime dateEnd,
                                                             @RequestParam(defaultValue = "DATETIME_ASC") TalonOrder daysOrder,
                                                             @RequestParam(defaultValue = "DATETIME_ASC") TalonOrder talonsOrder,
                                                             Principal principal) throws Exception {
        log.debug("getDoctorTalonsByParam " +
                "(size = {} " +
                "page = {} " +
                "dataStart = {} " +
                "dataEnd = {} " +
                "daysOrder = {} " +
                "talonsOrder = {})", size, page, dateStart, dateEnd, daysOrder, talonsOrder);

        Doctor doctor = this.validateDoctor(doctorId);
        UUID uuid = UUID.fromString(principal.getName());
        if (!uuid.equals(doctor.getUserId())) {
            log.error("doctor with id {} is not a valid UUID", doctorId);
            throw new AuthException("врач не является действительным UUID");
        }
        if (dateEnd == null) {
            dateEnd = dateStart.plusDays(doctorsTalonVisibilityDays);
        }
        if (dateEnd.isAfter(dateStart.plusDays(doctorsTalonVisibilityDays))) {
            log.error("The end date = {} is longer doctorsTalonVisibilityDays = {]" + dateEnd, doctorsTalonVisibilityDays);
            throw new ParamException("Врач запрашивает талоны на срок до {} дней включительно" + doctorsTalonVisibilityDays);
        }
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition =
                structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctorId);
        if (statusAndPosition.status().equals(EmployeeStatus.FIRED)) {
            log.debug("doctor with id: {} is fired", doctorId);
            throw new BusinessValidationException("doctor with id: " + doctorId + " is fired");
        }
        GetDoctorTalonsByParamResp doctorTalonsByParamResp = this.doctorBusinessService.getDoctorTalonsByParamResp(doctor, size, page, dateStart, dateEnd, daysOrder, talonsOrder);
        log.debug("GetDoctorTalonsByParamResp: {}", doctorTalonsByParamResp);
        return doctorTalonsByParamResp;
    }

    private Doctor validateDoctor(Long doctorId) {
        Doctor doctor = this.doctorService.findDoctorById(doctorId);
        if (doctor == null) {
            log.error("doctor with id {} not found", doctorId);
            throw new ParamException("врач  не найден");
        }
        return doctor;
    }

    /* todo Михаил Солодейников
     доктор получает полную информацию о талоне

     необходимо проверить:
      - талон существует
      - авторизованный пользователь является доктором-владельцем талона
     */
    @GetMapping("/full-info")
    public GetTalonInfoResp getTalonFullInfo(@RequestParam Long talonId, Principal principal) {
        log.debug("[getTalonInfoResp request] talonId={}", talonId);
        log.debug("[getTalonInfoResp request] principal={}", principal);
        Talon talon = talonService.findTalonById(talonId)
                .orElseThrow(() -> new EntityNotFoundException("Talon with id " + talonId + " not found"));
        UUID doctorUserId = UUID.fromString(principal.getName());
        if (!doctorUserId.equals(talon.getDoctor().getUserId())) {
            log.debug("doctor with id {} tried to access talon {}", doctorUserId, talonId);
            throw new TalonOwnershipException("Doctor is not the owner of the talon: " + talonId);
        }
        GetTalonInfoResp resp = talonBusinessService.getTalonFullInfo(talon);
        log.debug("getTalonFullInfo result: {}", resp);
        return resp;
    }

}