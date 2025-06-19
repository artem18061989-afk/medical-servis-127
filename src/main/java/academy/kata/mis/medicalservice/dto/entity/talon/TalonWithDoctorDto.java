package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record TalonWithDoctorDto(long id,
                                 LocalDateTime dateTime,
                                 DoctorShortDto doctor) {
}