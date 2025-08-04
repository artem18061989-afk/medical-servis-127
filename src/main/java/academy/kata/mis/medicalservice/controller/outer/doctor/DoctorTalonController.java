package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorTalonsByParamResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.model.exception.TalonOwnershipException;
import academy.kata.mis.medicalservice.service.DoctorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
    private final TalonService talonService;
    private final PersonFeignClient personFeignClient;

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

    /*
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
    public GetDoctorTalonsByParamResp getDoctorTalonsByParam(Long doctorId,
                                                             int size,
                                                             int page,
                                                             LocalDateTime dateStart,
                                                             LocalDateTime dateEnd,
                                                             TalonOrder daysOrder,
                                                             TalonOrder talonsOrder) {
        return null;
    }

    /* todo Михаил Солодейников
     доктор получает полную информацию о талоне

     необходимо проверить:
      - талон существует
      - авторизованный пользователь является доктором-владельцем талона
     */
    @GetMapping("/full-info")
    public GetTalonInfoResp getTalonFullInfo(@RequestParam Long talonId, Principal principal) {
        Talon talon = talonService.findTalonById(talonId)
                .orElseThrow(() -> {
                    log.error("Talon with id {} does not exist", talonId);
                    return new NotFoundException("Talon with id: " + talonId + " does not exist");
                });

        JwtAuthentication jwtAuthentication = (JwtAuthentication) principal;
        if (jwtAuthentication.getUserId() != talon.getDoctor().getUserId()) {
            log.error("Doctor with id {} is not the owner of talon {}", jwtAuthentication.getUserId(), talonId);
            throw new TalonOwnershipException("Doctor is not the owner of the talon: " + talonId);
        }

        PersonShortDto personShortDto = personFeignClient.getPersonShortDto(talon.getPatient().getPersonId());
        PatientShortDto patientShortDto = new PatientShortDto(talon.getPatient().getPersonId(), personShortDto);

        TalonWithPatientDto talonWithPatientDto = new TalonWithPatientDto(
                talon.getId(),
                talon.getDatetime(),
                patientShortDto
        );

        return new GetTalonInfoResp(talonWithPatientDto);
    }

}