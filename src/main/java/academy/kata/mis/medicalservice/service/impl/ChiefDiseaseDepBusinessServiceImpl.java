package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.dto.feign.DepartmentChiefAndIoChiefDTO;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.DiseaseRepository;
import academy.kata.mis.medicalservice.service.ChiefDiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChiefDiseaseDepBusinessServiceImpl implements ChiefDiseaseDepBusinessService {

    private final DiseaseDepService diseaseDepService;
    private final DiseaseRepository diseaseRepository;
    private final StructureFeignClient structureFeignClient;

    @Override
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(Doctor doctor,
                                                         Long diseaseId,
                                                         UsableStatus usableStatus) {
        // 1. Проверка статуса сотрудника через mis_structure_service
        validateEmployeeStatus(doctor.getEmployeeId());
        validateChiefRole(doctor);

        // 2. Проверка болезни
        Disease disease = diseaseRepository.findById(diseaseId)
                .orElseThrow(() -> {
                    log.error("Заболевание с id={} не найдено", diseaseId);
                    return new NotFoundException("Заболевание не найдено");
                });

        if (disease.getUsableStatus() != UsableStatus.ENABLE) {
            log.error("Заболевание {} недоступно (статус={})", diseaseId, disease.getUsableStatus());
            throw new BusinessValidationException("Заболевание недоступно (DISABLE)");
        }

        // 3. Проверка существующей записи
        CreateDiseaseDepResp response = diseaseDepService.findByDepartmentAndDisease(
                doctor.getDepartment().getDepartmentId(), diseaseId
        ).map(existing -> {
            existing.setUsableStatus(usableStatus);
            DiseaseDep updated = diseaseDepService.save(existing);
            return new CreateDiseaseDepResp(toDto(updated));
        }).orElseGet(() -> {
            DiseaseDep dep = diseaseDepService.createDiseaseDep(
                    doctor.getDepartment(), disease, usableStatus
            );
            return new CreateDiseaseDepResp(toDto(dep));
        });

        log.info("Создано/обновлено заболевание для doctorId={}, diseaseId={}, status={}",
                doctor.getEmployeeId(), diseaseId, usableStatus);
        log.debug("Возвращаем респонс: {}", response);

        return response;
    }

    @Override
    public DeleteDiseaseDepResp deleteDiseaseDep(Doctor doctor, Long diseaseDepId) {
        Long departmentId = doctor.getDepartment().getDepartmentId();

        // 1. Проверка статуса сотрудника и роли
        validateEmployeeStatus(doctor.getEmployeeId());
        validateChiefRole(doctor);

        // 2. Поиск записи
        DiseaseDep diseaseDep = diseaseDepService.findByIdAndDepartmentId(diseaseDepId, departmentId);

        // 2.1. Проверка, что уже не DISABLE
        if (diseaseDep.getUsableStatus() == UsableStatus.DISABLE) {
            log.error("Невозможно отключить заболевание {}: уже отключено", diseaseDepId);
            throw new BusinessValidationException("Невозможно отключить заболевание: уже отключено");
        }

        // 3. Проверка обращений
        if (diseaseDepService.hasAnyAppeals(diseaseDepId)) {
            log.error("Невозможно отключить заболевание {}: есть обращения", diseaseDepId);
            throw new BusinessValidationException("Невозможно отключить заболевание: есть обращения");
        }

        // 4. Мягкое удаление (смена статуса)
        diseaseDep.setUsableStatus(UsableStatus.DISABLE);
        diseaseDepService.save(diseaseDep);

        DeleteDiseaseDepResp response = new DeleteDiseaseDepResp(toDto(diseaseDep));

        log.info("Отключено заболевание diseaseDepId={} в отделении {}", diseaseDepId, departmentId);
        log.debug("Возвращаем респонс: {}", response);

        return response;
    }

    private void validateEmployeeStatus(Long employeeId) {
        var statusDto = structureFeignClient.getEmployeeStatusByEmployeeId(employeeId);

        if (statusDto == null) {
            log.error("Не найден статус для employeeId={}", employeeId);
            throw new BusinessValidationException("Статус сотрудника не найден");
        }

        if (!"WORK".equals(statusDto.status())) {
            log.error("Сотрудник {} не в статусе WORK (status={})", employeeId, statusDto.status());
            throw new BusinessValidationException("Сотрудник не является действующим (status=" + statusDto.status() + ")");
        }

        log.debug("Сотрудник {} успешно прошёл проверку статуса WORK", employeeId);
    }

    private void validateChiefRole(Doctor doctor) {
        Long departmentId = doctor.getDepartment().getDepartmentId();
        DepartmentChiefAndIoChiefDTO chiefs = structureFeignClient.getChiefs(departmentId);

        Long doctorEmployeeId = doctor.getEmployeeId();
        if (!doctorEmployeeId.equals(chiefs.chief()) && !doctorEmployeeId.equals(chiefs.ioChief())) {
            log.error("Доктор {} не является заведующим или ИО заведующего департамента {}",
                    doctorEmployeeId, departmentId);
            throw new BusinessValidationException("Доктор не является заведующим или ИО заведующего");
        }

        log.debug("Доктор {} успешно прошёл проверку роли заведующего/ИО для департамента {}",
                doctorEmployeeId, departmentId);
    }

    private DiseaseDepDto toDto(DiseaseDep dep) {
        return DiseaseDepDto.builder()
                .diseaseDepId(dep.getId())
                .diseaseId(dep.getDisease().getDiseaseId())
                .name(dep.getDisease().getName())
                .identifier(dep.getDisease().getIdentifier())
                .usableStatus(dep.getUsableStatus())
                .build();
    }
}
