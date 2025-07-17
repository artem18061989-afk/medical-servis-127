package academy.kata.mis.medicalservice.dto.entity.day;

import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record DoctorWithTalonsShortDto(LocalDate date,
                                       List<academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithTalonsShortDto> doctors) {
}
