package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetMedicalServicesDepByParamResp;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.DoctorNotFoundException;
import academy.kata.mis.medicalservice.model.exception.DoctorStatusException;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.MedicalServiceDepServiceBusiness;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@Slf4j
@RequiredArgsConstructor
@Validated
@RequestMapping("/api/medical/doctor/service/dep")
public class DoctorMedicalServicesDepController {
    private final DoctorService doctorService;
    private final MedicalServiceDepServiceBusiness medServiceDepServiceBusiness;
    private final StructureFeignClient structureFeignClient;

    /*
     доктор получает медицинские услуги своего отделения с пагинацией, с сортировкой, с параметрами
     делаешь задачу в 2 этапа
     1 этап
     - получаешь все услуги с пагинацией, сортировкой и параметрами
     2 этап
     - отправляешь запись в аудит о проделаннном событии
     - добавляешь 3 параметр булеан флаг по умолчанию фолз
     - если булеан флаг тру то передаешь в report-service все услуги с переданными параметрами но без пагинации
     - там формируешь exel файл и отправляешь его в file-api-service для хранения
     - ссылку на файл передаешь в notification-service для скачивания

     необходимо проверить что:
      - page >= 1
      - size >= 1
      - доктор существует
      - авторизованный пользователь является переданным доктором
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK

     параметры:
      - page - номер страницы (default = 1)
      - size - количество элементов на странице (default = 20)
      - serviceName - паттерн входит в имя медицинской услуги или игнорировать если не передан
      - identifier - идентификатор начинается с паттерна или игнорировать если не передан
      - order - сортировка (может быть несколько или дефолтная)
      - usableStatus - статус
     необходимо
      - можно модернизировать DirectoryOrder для использования если не сделано
      - вернуть все медицинские услуги отделения которые попадают в выборку
      - вернуть общее количество элементов для текущей выборки
     */
    @GetMapping("/{doctorId}")
    @Operation(summary = "Retrieve paginated medical services for doctor's department with" +
            "optional filtering and sorting")
    public ResponseEntity<GetMedicalServicesDepByParamResp>
    getMedicalServicesDepByParam(@RequestParam(defaultValue = "1")
                                 @Min(value = 1, message = "Parameter \"page\" should be 1 or greater") int page,
                                 @RequestParam(defaultValue = "20")
                                 @Min(value = 1, message = "Parameter \"size\" should be 1 or greater") int size,
                                 @PathVariable Long doctorId,
                                 @RequestParam(required = false) String serviceName,
                                 @RequestParam(required = false) String identifier,
                                 @RequestParam(required = false) List<DirectoryOrder> order, //на стороне сервиса
                                 //устанавливаю дефолтную сортировку по имени
                                 @RequestParam UsableStatus usableStatus,
                                 JwtAuthentication jwtAuthentication) {

        validateDoctorExists(doctorId);
        validateUserIsDoctor(doctorId, jwtAuthentication);
        validateDoctorHasStatusWork(doctorId);

        log.debug("Get request with parameters: page = {}, size = {}, doctorId = {}, serviceName = {}, " +
                        "identifier = {}, order = {}, usableStatus = {}", page, size, doctorId, serviceName, identifier,
                order, usableStatus);

        GetMedicalServicesDepByParamResp medServices = medServiceDepServiceBusiness
                .getAllMedServiceByDepIdWithPagination(page, size, doctorId, serviceName, identifier, order, usableStatus);

        log.debug("Response body: {}", medServices);

        return ResponseEntity.ok(medServices);
    }

    /// ////////////////////////////////////////////
    /// ///////////Общие методы валидации///////////
    /// ////////////////////////////////////////////

    //  доктор существует
    public void validateDoctorExists(Long doctorId) {
        if (!doctorService.existByDoctorId(doctorId)) {
            log.warn("Doctor with ID - {} not found.", doctorId);
            throw new DoctorNotFoundException("Doctor with ID " + doctorId + " not found.");
        }
    }

    // переданный доктор имеет статус работающего в structure-service
    public void validateDoctorHasStatusWork(Long doctorId) {
        GetEmployeeStatusDto employeeStatus = structureFeignClient.getEmployeeStatusByEmployeeId(doctorId);
        if (employeeStatus == null) {
            log.warn("Doctor with ID {} not found in structure-service", doctorId);
            throw new DoctorNotFoundException("Doctor not found");
        }

        if (!employeeStatus.status().equals(EmployeeStatus.WORK.name())) {
            log.warn("Doctor with ID {} have status {}", doctorId, employeeStatus.status());
            throw new DoctorStatusException("Doctor had been fired");
        }
    }

    // авторизованный пользователь является переданным доктором
    public void validateUserIsDoctor(Long doctorId, JwtAuthentication jwtAuthentication) {
        Doctor doctor = doctorService.findDoctorById(doctorId);
        UUID uuid = jwtAuthentication.getUserId();
        if (!doctor.getUserId().equals(uuid)) {
            log.warn("User with ID {} is not authenticated as doctor", doctorId);
            throw new AuthException("Current user is not doctor.");
        }
    }
}