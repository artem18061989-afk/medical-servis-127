package academy.kata.mis.medicalservice.dto.entity.organization;

import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;

public record OrganizationWithPatientShortDto(OrganizationShortDto organization,
                                              PatientShortDto patient) {
}
