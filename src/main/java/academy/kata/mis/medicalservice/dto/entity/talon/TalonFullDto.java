package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import lombok.Builder;

import java.time.LocalDateTime;
@Builder
public record TalonFullDto(long id,
                           LocalDateTime dateTime,
                           OrganizationDto organization,
                           DepartmentDto department,
                           DoctorDto doctor,
                           PatientShortDto patient) {
}
