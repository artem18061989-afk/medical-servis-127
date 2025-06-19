package academy.kata.mis.medicalservice.dto.entity.person;

import academy.kata.mis.medicalservice.model.enums.Gender;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record PersonShortDto(long personId,
                             String firstName,
                             String lastName,
                             String patronymic,
                             Gender gender,
                             LocalDate birthday) {
}
