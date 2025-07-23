package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithDoctorsShortDto;

import java.util.List;

public record GetCurrentUserDoctorsResp(List<OrganizationWithDoctorsShortDto> organizations) {
}

