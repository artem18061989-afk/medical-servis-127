package academy.kata.mis.medicalservice.dto.entity.passport;

import academy.kata.mis.medicalservice.model.enums.DocumentStatus;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record PassportDto(DocumentStatus status,
                          String number,
                          LocalDate dateStart) {
}
