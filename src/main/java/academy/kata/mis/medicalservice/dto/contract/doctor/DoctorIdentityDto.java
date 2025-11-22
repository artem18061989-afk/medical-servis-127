package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import lombok.Builder;
import java.util.UUID;

@Builder
public record DoctorIdentityDto(
        long employeeId,
        UUID userId,
        EmployeeStatus status,
        String positionName,
        long departmentId
) {}
