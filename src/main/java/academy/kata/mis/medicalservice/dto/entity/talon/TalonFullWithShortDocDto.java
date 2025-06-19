package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
 public record TalonFullWithShortDocDto (
        long id,
        LocalDateTime dateTime,
        OrganizationDto organization,
        DepartmentDto department,
        DoctorShortDto doctor,  // ← снова используем short
        PatientShortDto patient
) {}

