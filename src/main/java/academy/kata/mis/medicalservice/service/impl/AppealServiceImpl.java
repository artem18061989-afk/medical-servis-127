package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.service.AppealService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AppealServiceImpl implements AppealService {

    private final AppealRepository appealRepository;

    @Override
    public Appeal getAppealById(Long appeal_id) {
        return appealRepository.getAppealWithDiseaseDepAndDiseasesAndVisitsByAppealId(appeal_id);
    }
    @Override
    public Page<Appeal> findByPatientPersonIdAndStatus(Long patientId, AppealStatus status, Pageable pageable){
        return appealRepository.findByPatientPersonIdAndStatus(patientId, status, pageable);
    }
}