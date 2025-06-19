package academy.kata.mis.medicalservice.dto.entity.doctor;

import lombok.Builder;

@Builder
public record DoctorReportShortInfoDto(long employeeId,
                                       long personId,
                                       long departmentId,
                                       long medicalOrganizationId) {
}
