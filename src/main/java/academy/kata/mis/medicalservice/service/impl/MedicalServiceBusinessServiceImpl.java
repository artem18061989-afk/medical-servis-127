package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.service.AppealService;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import academy.kata.mis.medicalservice.service.MedicalServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.model.exception.InvalidAppealStatusException;
import jakarta.transaction.Transactional;

import java.util.Set;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalServiceBusinessServiceImpl implements MedicalServiceBusinessService {
    private final MedicalServiceService medicalServiceService;
    private final AppealService appealService;
    private final AppealRepository appealRepository;

    @Override
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits() {
        return medicalServiceService.getTomorrowVisits(LocalDate.now().plusDays(1));
    }

    @Transactional
    @Override
    public void updateAppealsStatusAndOrderIds(Set<Long> validAppealIds, AppealStatus status, Long orderId) {
        for (Long appealId : validAppealIds) {
            Appeal appeal = appealService.getAppealById(appealId);
            if (appeal == null) {
                throw new AppealNotFoundException("Appeal with id " + appealId + " not found");
            }
            if (appeal.getStatus() != AppealStatus.CLOSED) {
                throw new InvalidAppealStatusException("Appeal with id : " + appealId + " don't have status CLOSED");
            }
            appeal.setOrderId(orderId);
            appeal.setStatus(status);
            appealRepository.save(appeal);

        }
    }
}
