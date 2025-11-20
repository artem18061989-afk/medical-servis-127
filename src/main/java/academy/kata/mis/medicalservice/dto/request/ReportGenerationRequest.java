package academy.kata.mis.medicalservice.dto.request;

import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import lombok.Builder;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Builder
public record ReportGenerationRequest(
        String requestName,
        UUID ownerUuid,
        Long organizationId,
        ReportFormat reportFormat,
        List<Long> doctorsId,
        LocalDate dateStart,
        LocalDate dateEnd,
        Map<Long, Long> visitsCountByDoctor,
        Map<Long, Long> visitsCountByDepartment,
        Map<Long, Integer> uniquePatientsCountByOrg,
        Map<Long, Long> createdAppealsByOrg,
        Map<Long, Long> closedAppealsByOrg
) implements Serializable {}