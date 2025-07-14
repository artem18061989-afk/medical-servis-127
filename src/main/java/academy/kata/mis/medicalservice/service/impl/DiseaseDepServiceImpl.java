package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.repository.DiseaseDepRepository;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DiseaseDepServiceImpl implements DiseaseDepService {

    private final DiseaseDepRepository diseaseDepRepository;

    @Override
    public Page<DiseaseDepDto> getDiseaseByDep(long departmentId,
                                               String diseaseName,
                                               String identifier,
                                               UsableStatus usableStatus,
                                               Pageable pageable) {

        return diseaseDepRepository.findByFilters(departmentId, diseaseName,
                identifier, usableStatus, pageable);
    }


}
