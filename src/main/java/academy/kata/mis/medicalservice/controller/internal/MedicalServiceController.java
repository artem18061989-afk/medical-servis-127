package academy.kata.mis.medicalservice.controller.internal;

import academy.kata.mis.medicalservice.dto.contract.appeal.AppealValidationRequest;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortInfoDto;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealValidationResult;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortInfoDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithVisitsFullInfo;
import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.service.AppealService;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.time.LocalDate;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/internal/medical/")
@RequiredArgsConstructor
public class MedicalServiceController {
    private final AppealService appealService;
    private final VisitService visitService;
    private final MedicalServiceBusinessService medicalServiceBusinessService;
    private final DoctorService doctorService;

    @GetMapping("/visits/scheduled/tomorrow")
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits() {
        return medicalServiceBusinessService.getTomorrowVisits();
    }

    @GetMapping("doctors/with/services/for/period")
    public List<DoctorWithVisitsFullInfo> getActiveDoctorsForPeriod(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startTime, @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endTime) {
        return doctorService.getActiveDoctorsForPeriod(startTime.atStartOfDay(), endTime.atStartOfDay());
    }

    @PostMapping("/appeals/validate-for-order")
    public AppealValidationResult validateForOrder(@RequestBody AppealValidationRequest request) {
        Set<Long> appealIds = request.appealIds();
        AppealStatus requiredStatus = request.requiredStatus();
        Long organizationId = request.organizationId();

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
        nonMatchingOrganization.addAll(appealService.findAppealIdsNotBelongingToOrganization(appealIds, organizationId));

        boolean isValid = notFoundIds.isEmpty() && invalidStatusIds.isEmpty() && nonMatchingOrganization.isEmpty();

        for (Appeal appeal : appeals) {
            Map<LocalDateTime, List<Long>> visitToServices = new HashMap<>();

            for (Visit visit : appeal.getVisits()) {
                List<Long> medicalServiseList = visitService.findMedicalServiceIdsByVisit(visit);
                visitToServices.put(visit.getVisitTime(), medicalServiseList);
            }
            appeal_visitTimeToMedicalServiseMap.put(appeal.getId(), visitToServices);
        }
        return new AppealValidationResult(isValid, notFoundIds, invalidStatusIds, nonMatchingOrganization, appeal_visitTimeToMedicalServiseMap);
    }

    @GetMapping("/appeal/short-info")
    List<AppealShortInfoDto> getAppealShortInfo(@RequestParam Set<Long> visitIds) {
        return appealService.getAppealShortInfo(visitIds);
    }

    @GetMapping("doctors/short-info/for/period")
    public List<DoctorShortInfoDto> getDoctorShortInfo(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startTime,
                                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endTime) {
        return doctorService.getDoctorShortInfo(startTime.atStartOfDay(), endTime.atTime(19, 59));
    }
}
