package academy.kata.mis.medicalservice.dto.feign;

import java.time.LocalDateTime;

public record GetVisitTomorrowInfoDto(
        LocalDateTime visitDateTime,
        long patientId,
        long doctorPersonId,
        long employeeId,
        long departmentId,
        long medicalOrganizationId) {
}