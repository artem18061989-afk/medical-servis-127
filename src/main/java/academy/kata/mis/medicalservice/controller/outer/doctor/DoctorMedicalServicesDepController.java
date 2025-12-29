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
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.MedicalServiceDepService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
@RestController
@Slf4j
@RequiredArgsConstructor
@Validated
@RequestMapping("/api/medical/doctor/service/dep")
public class DoctorMedicalServicesDepController {
    private final DoctorService doctorService;
    private final MedicalServiceDepService medicalServiceDepService;
    private final StructureFeignClient structureFeignClient;

    /*
     доктор получает медицинские услуги своего отделения с пагинацией, с сортировкой, с параметрами
     делаешь задачу в 2 этапа
     1 этап
     - получаешь все услуги с пагинацией, сортировкой и параметрами
     2 этап
     - отправляешь запись в аудит о проделанном событии
     - добавляешь 3 параметр boolean флаг по умолчанию false
     - если boolean флаг то передаешь в репорт сервис все услуги с переданными параметрами но без пагинации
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
    public ResponseEntity<GetMedicalServicesDepByParamResp>
    getMedicalServicesDepByParam(@RequestParam(defaultValue = "1") @Min(1) int page,
                                 @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
                                 @PathVariable Long doctorId,
                                 @RequestParam(required = false) String serviceName,
                                 @RequestParam(required = false) String identifier,
                                 @RequestParam(required = false) List<DirectoryOrder> order, //на стороне сервиса
                                 //устанавливаю дефолтную сортировку по имени
                                 @RequestParam UsableStatus usableStatus,
                                 JwtAuthentication jwtAuthentication) {

        validateDoctorExists(doctorId);
        validateUserIsEconomist(doctorId, jwtAuthentication);
        validateEconomistHasStatusWork(doctorId);

        return ResponseEntity.ok(medicalServiceDepService.getAllMedicalServiceByDepIdWithPagination(page, size,
                doctorId, serviceName, identifier, order, usableStatus));
    }

    /// ////////////////////////////////////////////
    /// ///////////Общие методы валидации///////////
    /// ////////////////////////////////////////////

    //  доктор существует
    public void validateDoctorExists(Long doctorId) {
        if (!doctorService.existByDoctorId(doctorId)) {
            log.error("Doctor with ID - {} not found.", doctorId);
            throw new NotFoundException("Doctor with ID " + doctorId + " not found.");
        }
    }

    // переданный доктор имеет статус работающего в structure-service
    public void validateEconomistHasStatusWork(Long doctorId) {
        Optional<GetEmployeeStatusDto> employeeStatus = Optional.ofNullable(
                structureFeignClient.getEmployeeStatusByEmployeeId(doctorId));
        if (employeeStatus.isEmpty()) {
            log.error("Doctor with ID {} not found in structure-service", doctorId);
            throw new DoctorNotFoundException("Doctor not found");
        }

        GetEmployeeStatusDto getEmployeeStatusDTO = employeeStatus.get();
        if (!getEmployeeStatusDTO.status().equals(EmployeeStatus.WORK.name())) {
            log.error("Economist with ID {} have status {}", doctorId, getEmployeeStatusDTO.status());
            throw new DoctorStatusException("Doctor had been fired");
        }
    }

    // авторизованный пользователь является переданным доктором
    public void validateUserIsEconomist(Long doctorId, JwtAuthentication jwtAuthentication) {
        Doctor doctor = doctorService.findDoctorById(doctorId);
        UUID uuid = jwtAuthentication.getUserId();
        if (!doctor.getUserId().equals(uuid)) {
            log.error("User with ID {} is not authenticated as doctor", doctorId);
            throw new AuthException("Current user is not doctor.");
        }
    }
}