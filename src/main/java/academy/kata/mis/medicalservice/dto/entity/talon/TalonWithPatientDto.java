package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;

import java.time.LocalDateTime;

public record TalonWithPatientDto(long id,
                                  LocalDateTime dateTime,
                                  PatientShortDto patient) {
}
