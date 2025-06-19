package academy.kata.mis.medicalservice.dto.feign;

import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import lombok.Builder;

import java.util.List;

@Builder
public record GetOrganizationNamesWithIds(List<OrganizationShortDto> organizationNamesWithIds) {
}
