package academy.kata.mis.medicalservice.dto.contract.registrar;

import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithRegistrarsShortDto;

import java.util.List;

public record GetCurrentUserRegistrarsResp(List<OrganizationWithRegistrarsShortDto> organizations) {
}

