package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface DiseaseDepService {
    Page<DiseaseDepDto> getDiseaseByDep(long departmentId,
                                        String diseaseName,
                                        String identifier,
                                        UsableStatus usableStatus,
                                        Pageable pageable);

    boolean existsByDepartmentAndDisease(Long departmentId, Long diseaseId);

    DiseaseDep createDiseaseDep(Department department, Disease disease, UsableStatus usableStatus);

    DiseaseDep findByIdAndDepartmentId(Long diseaseDepId, Long departmentId);

    void deleteDiseaseDep(DiseaseDep diseaseDep);

    boolean hasAnyAppeals(Long diseaseDepId);

    Optional<DiseaseDep> findByDepartmentAndDisease(Long departmentId, Long diseaseId);

    DiseaseDep save(DiseaseDep diseaseDep);

    Disease findDiseaseByIdOrThrow(Long diseaseId);

    boolean isDiseaseEnabled(Long diseaseId);
}
