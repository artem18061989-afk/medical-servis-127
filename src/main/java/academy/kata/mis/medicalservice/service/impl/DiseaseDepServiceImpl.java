package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.repository.DiseaseDepRepository;
import academy.kata.mis.medicalservice.repository.DiseaseRepository;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiseaseDepServiceImpl implements DiseaseDepService {
    private final DiseaseDepRepository diseaseDepRepository;
    private final AppealRepository appealRepository;
    private final DiseaseRepository diseaseRepository;

    @Override
    public Page<DiseaseDepDto> getDiseaseByDep(long departmentId,
                                               String diseaseName,
                                               String identifier,
                                               UsableStatus usableStatus,
                                               Pageable pageable) {
        return diseaseDepRepository.findByFilters(departmentId, diseaseName,
                identifier, usableStatus, pageable);
    }

    @Override
    public boolean existsByDepartmentAndDisease(Long departmentId, Long diseaseId) {
        return diseaseDepRepository.existsByDepartmentIdAndDiseaseId(departmentId, diseaseId);
    }

    @Override
    public DiseaseDep createDiseaseDep(Department department, Disease disease, UsableStatus usableStatus) {
        DiseaseDep diseaseDep = new DiseaseDep();
        diseaseDep.setDepartment(department);
        diseaseDep.setDisease(disease);
        diseaseDep.setUsableStatus(usableStatus);

        DiseaseDep saved = diseaseDepRepository.save(diseaseDep);

        log.debug("Создан DiseaseDep: id={}, departmentId={}, diseaseId={}, status={}",
                saved.getId(),
                department.getDepartmentId(),
                disease.getDiseaseId(),
                usableStatus);

        return saved;
    }

    @Override
    public DiseaseDep findByIdAndDepartmentId(Long diseaseDepId, Long departmentId) {
        return diseaseDepRepository.findByIdAndDepartmentId(diseaseDepId, departmentId)
                .orElseThrow(() -> {
                    log.error("DiseaseDep not found with id={} and departmentId={}", diseaseDepId, departmentId);
                    return new NotFoundException("DiseaseDep not found with id: " + diseaseDepId
                            + " and departmentId: " + departmentId);
                });
    }

    @Override
    @Transactional
    public void deleteDiseaseDep(DiseaseDep diseaseDep) {
        diseaseDepRepository.delete(diseaseDep);
    }


    @Override
    public boolean hasAnyAppeals(Long diseaseDepId) {
        return appealRepository.existsAnyAppealsByDiseaseDepId(diseaseDepId);
    }

    @Override
    public Optional<DiseaseDep> findByDepartmentAndDisease(Long departmentId, Long diseaseId) {
        return diseaseDepRepository.findByDepartmentIdAndDiseaseId(departmentId, diseaseId);
    }

    @Override
    @Transactional
    public DiseaseDep save(DiseaseDep diseaseDep) {
        return diseaseDepRepository.save(diseaseDep);
    }

    @Override
    public Disease findDiseaseByIdOrThrow(Long diseaseId) {
        return diseaseRepository.findById(diseaseId)
                .orElseThrow(() -> new NotFoundException("Заболевание не найдено"));
    }

    @Override
    public boolean isDiseaseEnabled(Long diseaseId) {
        Disease disease = findDiseaseByIdOrThrow(diseaseId);
        return disease.getUsableStatus() == UsableStatus.ENABLE;

    }
}
