package academy.kata.mis.medicalservice.dto.entity.doctor;

import lombok.Builder;

import java.util.Set;
import java.util.UUID;

@Builder
public record DoctorShortInfoDto(UUID uuid,
                                 Long orgId,
                                 Long employeeId,
                                 Long personId,
                                 Long departmentId,
                                 Set<Long> visitsId
) {
}
