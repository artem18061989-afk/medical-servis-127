package academy.kata.mis.medicalservice.dto.entity.day;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithTalonsShortDto;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record DayWithDoctorsDto(LocalDate date,
                                List<DoctorWithTalonsShortDto> doctors) {
}
