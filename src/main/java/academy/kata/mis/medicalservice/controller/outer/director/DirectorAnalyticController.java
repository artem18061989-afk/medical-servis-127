package academy.kata.mis.medicalservice.controller.outer.director;

import academy.kata.mis.auditclient.annotation.AuditClient;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.director.GetOrganizationEmployeesInfoResp;
import academy.kata.mis.medicalservice.dto.contract.director.GetReportResp;
import academy.kata.mis.medicalservice.dto.request.CreateReportForPatientsRequest;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import academy.kata.mis.medicalservice.model.exception.BadParamException;
import academy.kata.mis.medicalservice.model.exception.DoctorStatusException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.DirectorBusinessService;
import academy.kata.mis.medicalservice.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@PreAuthorize("hasAnyAuthority('DIRECTOR')")
@Slf4j
@AuditClient
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/director/analytic")
public class DirectorAnalyticController {
    private final DoctorService doctorService;
    private final DirectorBusinessService directorBusinessService;
    private final String employeeWorkStatus = "WORK";
    private final StructureFeignClient structureFeignClient;

    @Value("${spring.application.name}")
    private String appName;

    /*
     директор получает всех сотрудников своего учреждения сгруппированных по отделениям
     задачу выполнить в 3 этапа
     1 этап:
     - вернуть докторов без ио и директора, заведующих и ио заведующих
     - не делать запросы в другие микросервисы - если данных нет - сэтим null
     - написать тесты
     2 этап:
     - сделать запросы в другие микросервисы, наполнить недостающие данные в респонсе
     - править тесты
     3 этап
     - добавить во входящие параметры булеан флаг, и page и size для пагинации (еслу будет легко можно добавить сортировку)
     если флаг tru то надо:
       после прохождения проверок продолжить выполнеие задачи в отдельном комплитбл фьюче а пользователю вернуть статус 200,
       в report-service сформировать exel-документ со всеми врачами, завами и тд,
       сохранить файл в file-api-service,
       отправить главному врачу ссылку для скачивания,
       отправить ссылку для скачивания в notification-service и уведомить доктора
     а если false то надо:
       вернуть докторов с пагинацией по отделениям в этом же потоке

     необходимо проверить что:
      - доктор существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
      - доктор является директором или ИО директора его организации
     необходимо:
      - вернуть всех сотрудников организации
     */
    public GetOrganizationEmployeesInfoResp getOrganizationEmployeesInfo(Long doctorId) {
        return null;
    }


    /* todo Артем Цюпа
     директор создает отчет по проделанной работе за определенный период

     необходимо проверить что:
      - доктор существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
      - доктор является директором или ИО директора его организации
     параметры:
      - doctorsId - коллекция ид докторов.
      - dateStart - дата начала выборки
      - dateEnd - дата конца выборки
     необходимо:
      - собрать все посещения в которых участвовали переданные врачи в указанный диапазон дней,
        надо высчитать сколько раз была оказана каждая услуга каждым врачем (по отдельности),
        надо высчитать сколько денег заработал каждый врач (учитывая что услуга стоит в разное время разные деньги),
        надо сформировать сводный отчет в котором будет понятно
         - сколько сделал каждый врач по количеству услуг и итого денег за период
         - врачи должны быть сгруппированы по отделениям и суммированы результаты всех врачей
         - отделения должны быть сгруппированы в организацию и суммированы резудьтаты всех отделений
      - отчет может быть предоставлен в формате reportFormat
      - отчет необходимо отправить в репорт сервис на формирование
      - отчет необходимо сохранить в ms_file_api с uuid собственника - doctorId
      - на почту и в телеграмм главного врача необходимо отправить ссылку для скачивания отчета
      - необходимо отправить доктору в notification-service ссылку для скачивания отчета
     */
    @GetMapping("/get-report")
    public GetReportResp createReportForJob(@RequestParam long doctorId,
                                            @RequestParam ReportFormat reportFormat,
                                            @RequestParam List<Long> doctorsId,
                                            @RequestParam LocalDate dateStart,
                                            @RequestParam LocalDate dateEnd,
                                            JwtAuthentication authentication) {

        log.info("Creating report for doctor id: " + doctorId);

        final Doctor currentDoctor = doctorService.findDoctorById(doctorId);

        if (currentDoctor == null) {
            log.error("Doctor not found");
            throw new NotFoundException("Doctor not found");
        }

        if (!(authentication.getUserId().equals(currentDoctor.getUserId()))) {
            log.error("Current user is not a doctor in request parameters");
            throw new BadParamException("Current user is not a doctor in request parameters");
        }

        if (!(employeeWorkStatus.equals(structureFeignClient.getEmployeeStatusByEmployeeId(doctorId).status()))) {
            log.error("Current doctor dont work at now");
            throw new DoctorStatusException("Current doctor dont work at now");
        }

        if (!(structureFeignClient.getDoctorInfo(doctorId).positionShortDto().name().contains("DIRECTOR"))) {
            log.error("Doctor in request parameters is not a director");
            throw new DoctorStatusException("Doctor in request parameters is not a director");
        }

        if (dateEnd.isBefore(dateStart)) {
            log.error("EndDate cannot be before StartDate");
            throw new BadParamException("EndDate cannot be before StartDate");
        }

        GetReportResp responseDto = directorBusinessService.createDoctorsReportAndPutInDatabase(doctorId, doctorsId, dateStart, dateEnd, reportFormat);

        log.info("success created report for doctor id: " + doctorId);
        return responseDto;
    }

    /* todo Алексей Блудин
    директор создает отчет по количеству посещений пациентов к врачам в разрезе отделений

     необходимо проверить что:
      - доктор существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - авторизованный пользователь является переданным доктором
      - доктор является директором или ИО директора его организации
     параметры:
      - doctorsId - коллекция ид докторов.
      - dateStart - дата начала выборки
      - dateEnd - дата конца выборки
     необходимо:
      - собрать все посещения в которых участвовали переданные врачи в указанный диапазон дней,
        надо высчитать сколько посещений было у каждого доктора в указанный период,
        надо высчитать сколько посещений было в каждом отделении в указанный период,
        надо выссчитать сколько было уникальных пациентов у переданных докторов за указанный период в разрезе организации
        надо высчитать сколько было создано и закрыто обращений у переданных докторов за указанный период в разрезе организации
      - отчет может быть предоставлен в формате reportFormat
      - отчет необходимо отправить в репорт сервис на формирование
      - отчет необходимо сохранить в ms_file_api с uuid собственника - doctorId
      - на почту и в телеграмм главного врача необходимо отправить ссылку для скачивания отчета
      - необходимо вернуть редирект с ссылкой для скачивания отчета
     */
    @PostMapping("/visits-report")
    @Operation(summary = "Создание отчета по посещениям пациентов к врачам",
            description = "Создание отчета по количеству посещений пациентов к врачам в разрезе отделений.")
    public GetReportResp createReportForPatients(@Valid @RequestBody CreateReportForPatientsRequest request) {
        log.debug("[CreateReportForPatients request] doctorId={}", request.doctorsId());

        validateDoctorExists(request.doctorId());

        Doctor doctor = doctorService.findDoctorById(request.doctorId());
        validateUserIsDoctor(doctor);

        doctorService.validateEmployeeStatus(request.doctorId());

        doctorService.validateDoctorPositionIsDirectorOrIODirector(request.doctorId());

        validateStartEndDates(request.dateStart(), request.dateEnd());

        return directorBusinessService.createReportDoctorVisitsDuringTimePeriod(request.doctorId(),
                                                                        doctor.getUserId(),
                                                                        doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                                                                        request.reportFormat(),
                                                                        request.doctorsId(),
                                                                        request.dateStart(),
                                                                        request.dateEnd());

    }

    // ==========  VALIDATORS  ==========
    private void validateDoctorExists(long doctorId) {
        if (!doctorService.existByDoctorId(doctorId)) {
            log.error("Doctor with ID - {} not found in DB.", doctorId);
            throw new NotFoundException("Doctor with ID " + doctorId + " not found in DB.");
        }
    }

    private void validateUserIsDoctor(Doctor doctor) {
        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUserId = (UUID) authentication.getPrincipal();
        if (!doctor.getUserId().equals(authUserId)) {
            log.error("Access denied: user {} tried to access doctor {}", authUserId, doctor.getUserId());
            throw new AccessDeniedException("Access denied to doctor data");
        }
    }

    private void validateStartEndDates(LocalDate start, LocalDate end) {
        if (start.isAfter(end)) {
            log.error("Invalid date range: start date {} is after end date {}", start, end);
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
    }
}
