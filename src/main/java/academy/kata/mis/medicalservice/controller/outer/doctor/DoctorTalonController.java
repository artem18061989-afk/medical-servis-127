package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorCurrentDayTalonsResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorTalonsByParamResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;
import academy.kata.mis.medicalservice.service.impl.TalonServiceImpl;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.time.LocalDateTime;

@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@RequestMapping("/api/medical/doctor/talon")
public class DoctorTalonController {

    TalonServiceImpl talonService;

    PersonFeignClient personFeignClient;

    /*
     доктор получает свои талоны на сегодня

     необходимо проверить:
      - доктор существует
      - авторизованный пользователь является переданным доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     необходимо:
      - вернуть все талоны доктора на сегодняшний день отсортированные по времени приема
     */
    public GetDoctorCurrentDayTalonsResp getDoctorCurrentDayTalons(Long doctorId) {
        return null;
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
    @GetMapping("/full/info")
    public GetTalonInfoResp getTalonFullInfo(@RequestParam Long talonId, Principal principal) {
        Talon talon = talonService.getById(talonId);
        principal = (Principal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        JwtAuthentication jwtAuthentication = (JwtAuthentication) principal;
        if (talon != null && jwtAuthentication.getUserId() == talon.getDoctor().getUserId()) {
            PersonShortDto  personShortDto = personFeignClient.getPersonShortDto(talon.getPatient().getPersonId());
            PatientShortDto patientShortDto = new PatientShortDto(personShortDto.personId(), personShortDto);
            TalonWithPatientDto talonWithPatientDto = new TalonWithPatientDto(talon.getPatient().getPersonId(), talon.getDatetime(), patientShortDto);

            return new GetTalonInfoResp(talonWithPatientDto);
        }
        return null;
    }
}