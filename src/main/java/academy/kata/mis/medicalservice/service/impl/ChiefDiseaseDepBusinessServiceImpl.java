package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.DiseaseRepository;
import academy.kata.mis.medicalservice.service.ChiefDiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import academy.kata.mis.medicalservice.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChiefDiseaseDepBusinessServiceImpl implements ChiefDiseaseDepBusinessService {

    private final DoctorService doctorService;
    private final DiseaseDepService diseaseDepService;
    private final DiseaseRepository diseaseRepository;

    @Override
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(Long doctorId,
                                                         Long diseaseId,
                                                         UsableStatus usableStatus) {
        // 1. Проверка доктора
        Doctor doctor = doctorService.findDoctorById(doctorId);
        doctorService.validateEmployeeStatus(doctorId);
        validateChiefRole(doctor);

        // 2. Проверка болезни
        Disease disease = diseaseRepository.findById(diseaseId)
                .orElseThrow(() -> new NotFoundException("Заболевание не найдено"));
        if (disease.getUsableStatus() != UsableStatus.ENABLE) {
            throw new BusinessValidationException("Заболевание недоступно (DISABLE)");
        }

        // 3. Проверка существующей записи
        return diseaseDepService.findByDepartmentAndDisease(
                doctor.getDepartment().getDepartmentId(), diseaseId
        ).map(existing -> {
            existing.setUsableStatus(usableStatus);
            DiseaseDep updated = diseaseDepService.save(existing);

            DiseaseDepDto dto = DiseaseDepDto.builder()
                    .diseaseDepId(updated.getId())
                    .diseaseId(updated.getDisease().getDiseaseId())
                    .name(updated.getDisease().getName())
                    .identifier(updated.getDisease().getIdentifier())
                    .usableStatus(updated.getUsableStatus())
                    .build();

            return new CreateDiseaseDepResp(dto);
        }).orElseGet(() -> {
            DiseaseDep dep = diseaseDepService.createDiseaseDep(
                    doctor.getDepartment(), disease, usableStatus
            );

            DiseaseDepDto dto = DiseaseDepDto.builder()
                    .diseaseDepId(dep.getId())
                    .diseaseId(dep.getDisease().getDiseaseId())
                    .name(dep.getDisease().getName())
                    .identifier(dep.getDisease().getIdentifier())
                    .usableStatus(dep.getUsableStatus())
                    .build();

            return new CreateDiseaseDepResp(dto);
        });
    }

    @Override
    public DeleteDiseaseDepResp deleteDiseaseDep(Long doctorId,
                                                 Long departmentId,
                                                 Long diseaseDepId) {
        // 1. Проверка доктора
        Doctor doctor = doctorService.findDoctorById(doctorId);
        doctorService.validateEmployeeStatus(doctorId);
        validateChiefRole(doctor);

        if (!Long.valueOf(doctor.getDepartment().getDepartmentId()).equals(departmentId)) {
            throw new BusinessValidationException("Доктор не является заведующим указанного отделения");
        }

        // 2. Поиск и удаление
        DiseaseDep diseaseDep = diseaseDepService.findByIdAndDepartmentId(diseaseDepId, departmentId);

        // Проверка активных обращений
        if (diseaseDepService.hasActiveAppeals(diseaseDepId)) {
            throw new BusinessValidationException("Невозможно удалить заболевание: есть активные обращения");
        }

        diseaseDepService.deleteDiseaseDep(diseaseDep);

        DiseaseDepDto dto = DiseaseDepDto.builder()
                .diseaseDepId(diseaseDep.getId())
                .diseaseId(diseaseDep.getDisease().getDiseaseId())
                .name(diseaseDep.getDisease().getName())
                .identifier(diseaseDep.getDisease().getIdentifier())
                .usableStatus(diseaseDep.getUsableStatus())
                .build();

        return new DeleteDiseaseDepResp(dto);
    }

    // Валидация роли в бизнес-сервисе (заглушка для 1 этапа)
    private void validateChiefRole(Doctor doctor) {
        log.info("Валидация роли заведующего для doctorId: {} (заглушка)", doctor.getEmployeeId());
    }
}
