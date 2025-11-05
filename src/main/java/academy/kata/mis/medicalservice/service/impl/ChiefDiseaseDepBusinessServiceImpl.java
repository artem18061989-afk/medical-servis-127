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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChiefDiseaseDepBusinessServiceImpl implements ChiefDiseaseDepBusinessService {

    private final DiseaseDepService diseaseDepService;
    private final DiseaseRepository diseaseRepository;

    @Override
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(Doctor doctor,
                                                         Long diseaseId,
                                                         UsableStatus usableStatus) {
        // 1. Проверка болезни
        Disease disease = diseaseRepository.findById(diseaseId)
                .orElseThrow(() -> {
                    log.error("Заболевание с id={} не найдено", diseaseId);
                    return new NotFoundException("Заболевание не найдено");
                });

        if (disease.getUsableStatus() != UsableStatus.ENABLE) {
            log.error("Заболевание {} недоступно (статус={})", diseaseId, disease.getUsableStatus());
            throw new BusinessValidationException("Заболевание недоступно (DISABLE)");
        }

        // 2. Проверка существующей записи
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

        log.debug("Создано/обновлено заболевание для doctorId={}, diseaseId={}, status={}",
                doctor.getEmployeeId(), diseaseId, usableStatus);
        log.debug("Возвращаем респонс: {}", response);

        return response;
    }

    @Override
    public DeleteDiseaseDepResp deleteDiseaseDep(Doctor doctor, Long diseaseDepId) {
        Long departmentId = doctor.getDepartment().getDepartmentId();

        // 1. Поиск записи
        DiseaseDep diseaseDep = diseaseDepService.findByIdAndDepartmentId(diseaseDepId, departmentId);

        // 2. Проверка, что уже не DISABLE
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

        log.debug("Отключено заболевание diseaseDepId={} в отделении {}", diseaseDepId, departmentId);
        log.debug("Возвращаем респонс: {}", response);

        return response;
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

