package academy.kata.mis.medicalservice.dto.entity.organization;

import lombok.Builder;

@Builder
public record OrganizationShortDto(long id,
                                   String name) {
}
