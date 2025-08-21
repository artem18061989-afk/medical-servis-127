package academy.kata.mis.medicalservice.controller.internal;

import academy.kata.mis.medicalservice.dto.contract.appeal.AppealValidationRequest;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealValidationResult;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.service.AppealService;
import academy.kata.mis.medicalservice.service.VisitService;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.List;

@RestController
@RequestMapping("/internal/medical/")
@RequiredArgsConstructor
public class MedicalServiceController {
    private final AppealService appealService;
    private final VisitService visitService;
    private final MedicalServiceBusinessService medicalServiceBusinessService;

    @GetMapping("/visits/scheduled/tomorrow")
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits() {
        return medicalServiceBusinessService.getTomorrowVisits();
    }

    @PostMapping("/appeals/validate-for-order")
    public AppealValidationResult validateForOrder(
            @RequestBody AppealValidationRequest request
    ) {
        Set<Long> appealIds = request.appealIds();
        AppealStatus requiredStatus = request.requiredStatus();
        Long organizationId = request.organizationId();

        if (appealIds == null || appealIds.isEmpty()) {
            throw new IllegalArgumentException("Appeal IDs cannot be null or empty");
        }
        if (requiredStatus == null) {
            throw new IllegalArgumentException("Required status cannot be null");
        }
        if (organizationId == null || organizationId <= 0) {
            throw new IllegalArgumentException("Organization ID cannot be null or less zero");
        }

        Set<Appeal> appeals = appealService.getAllAppealsByIds(appealIds);
        Set<Long> notFoundIds = new HashSet<>(appealIds);
        Set<Long> invalidStatusIds = new HashSet<>();
        Set<Long> nonMatchingOrganization = new HashSet<>();
        Map<Long, Map<LocalDateTime, List<Long>>> appeal_visitTimeToMedicalServiseMap = new HashMap<>();


        notFoundIds.removeAll(appeals.stream().map(Appeal::getId).collect(Collectors.toSet()));

        for (Appeal appeal : appeals) {
            if (!requiredStatus.equals(appeal.getStatus())) {
                invalidStatusIds.add(appeal.getId());

            }

        }
        nonMatchingOrganization.addAll(
                appealService.findAppealIdsNotBelongingToOrganization(appealIds,
                        organizationId));

        boolean isValid = notFoundIds.isEmpty()
                          && invalidStatusIds.isEmpty()
                          && nonMatchingOrganization.isEmpty();


        for (Appeal appeal : appeals) {
            Map<LocalDateTime, List<Long>> visitToServices = new HashMap<>();

            for (Visit visit : appeal.getVisits()) {
                List<Long> medicalServiseList = visitService.findMedicalServiceIdsByVisit(visit);
                visitToServices.put(visit.getVisitTime(), medicalServiseList);
            }
            appeal_visitTimeToMedicalServiseMap.put(appeal.getId(), visitToServices);
        }


        return new AppealValidationResult(
                isValid,
                notFoundIds,
                invalidStatusIds,
                nonMatchingOrganization,
                appeal_visitTimeToMedicalServiseMap
        );
    }


    @PutMapping("/appeals/update-status")
    void updateAppealsStatusAndOrderIds(
            @RequestBody Set<Long> validAppealIds,
            @RequestParam AppealStatus status,
            @RequestParam Long orderId
    ) {
        medicalServiceBusinessService.updateAppealsStatusAndOrderIds(
                validAppealIds,
                status,
                orderId);
    }
}

