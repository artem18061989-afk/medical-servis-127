package academy.kata.mis.medicalservice.dto.entity.appeal;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record AppealValidationResult(
        boolean isValid,
        Set<Long> notFoundIds,
        Set<Long> invalidStatusIds,
        Set<Long> nonMatchingOrganization,
        Map<Long, Map<LocalDateTime, List<Long>>> appeal_visitTimeToMedicalServiseMap
) {
}
