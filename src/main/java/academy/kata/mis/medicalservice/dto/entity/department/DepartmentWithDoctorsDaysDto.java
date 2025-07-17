package academy.kata.mis.medicalservice.dto.entity.department;

import academy.kata.mis.medicalservice.dto.entity.day.DoctorWithTalonsShortDto;

import java.util.List;

public record DepartmentWithDoctorsDaysDto(DepartmentShortDto department,
                                           List<DoctorWithTalonsShortDto> days) {

}
