package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface DiseaseDepService {
    Page<DiseaseDepDto> getDiseaseByDep(long departmentId,
                                        String diseaseName,
                                        String identifier,
                                        UsableStatus usableStatus,
                                        Pageable pageable);

}
