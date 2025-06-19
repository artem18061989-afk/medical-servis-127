package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record TalonWithDoctorAndPatientDto(long id,
                                           LocalDateTime dateTime,
                                           DoctorDto doctor,
                                           OrganizationDto organization,
                                           DepartmentShortDto department,
                                           PatientShortDto patient) {
}