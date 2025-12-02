package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortInfoDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface AppealService {
    Appeal getAppealById(Long appeal_id);

    Page<Appeal> findByPatientPersonIdAndStatus(Long patientId, AppealStatus status, Pageable pageable);

    Set<Appeal> getAllAppealsByIds(Set<Long> appealIDs);

    Set<LocalDateTime> findVisitTimesByAppealId(Long appealId);

    List<Long> findAppealIdsNotBelongingToOrganization(Set<Long> appealIds, Long organizationId);

    Appeal getAppealByIdWithFullVisitDetails(Long appealId);

    List<AppealShortInfoDto> getAppealShortInfo(Set<Long> visitIds);
    Appeal findAppealByPatientAndAppeal(Long appealId, Long patientId);
}
