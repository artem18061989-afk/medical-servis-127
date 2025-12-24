package academy.kata.mis.medicalservice.dto.entity.service;

public record ServiceReportDto(
        Long departmentOrganisationId,
        Long doctorDepartmentId,
        Long doctorId,
        Long serviceFromServiceBookId,
        Double servicePrice) {
}