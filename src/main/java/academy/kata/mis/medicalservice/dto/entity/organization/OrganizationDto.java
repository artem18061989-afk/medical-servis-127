package academy.kata.mis.medicalservice.dto.entity.organization;

import lombok.Builder;

@Builder
public record OrganizationDto(long id,
                              String name,
                              String address) {
}