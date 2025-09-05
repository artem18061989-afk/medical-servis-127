package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;

import java.util.Set;
import java.util.List;

public interface MedicalServiceBusinessService {
    List<GetVisitTomorrowInfoDto> getTomorrowVisits();

    void updateAppealsStatusAndOrderIds(
            Set<Long> validAppealIds,
            AppealStatus status,
            Long orderId
    );
}
