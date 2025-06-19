package academy.kata.mis.medicalservice.dto.entity.organization;

import academy.kata.mis.medicalservice.dto.entity.registrar.RegistrarShortDto;
import lombok.Builder;

import java.util.List;

@Builder
public record OrganizationWithRegistrarsShortDto(OrganizationShortDto organization,
                                                 List<RegistrarShortDto> registrars) {
}
