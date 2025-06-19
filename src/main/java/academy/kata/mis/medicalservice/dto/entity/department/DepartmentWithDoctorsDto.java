package academy.kata.mis.medicalservice.dto.entity.department;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import lombok.Builder;

import java.util.List;

@Builder
public record DepartmentWithDoctorsDto(DepartmentShortDto department,
                                       List<DoctorShortDto> doctors) {
}
