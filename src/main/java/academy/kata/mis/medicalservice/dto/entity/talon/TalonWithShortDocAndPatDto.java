package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record TalonWithShortDocAndPatDto(long id,
                                         LocalDateTime dateTime,
                                         PatientShortDto patient,
                                         DoctorShortDto doctor) {
}
