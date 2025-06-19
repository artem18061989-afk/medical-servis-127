package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithPatientShortDto;

import java.util.List;

public record GetCurrentUserPatientsResp(List<OrganizationWithPatientShortDto> patients) {
}
