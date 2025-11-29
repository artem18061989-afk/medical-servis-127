package academy.kata.mis.medicalservice.dto.entity.service;

import java.time.LocalDate;

public record ServiceShortDto(
        Long doctorId,
        Long doctorDepartmentId,
        Long doctorDepartmentOrganisationId,
        Long serviceFromServiceBookId,
        LocalDate serviceTime
) {
}
