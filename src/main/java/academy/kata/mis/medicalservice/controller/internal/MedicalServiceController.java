package academy.kata.mis.medicalservice.controller.internal;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithVisitsFullInfo;
import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.time.LocalDate;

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
}
