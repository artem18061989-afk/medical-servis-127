package academy.kata.mis.medicalservice.dto.entity.person;

import academy.kata.mis.medicalservice.dto.entity.passport.PassportDto;
import academy.kata.mis.medicalservice.dto.entity.personcontact.ContactDto;
import academy.kata.mis.medicalservice.model.enums.Gender;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record PersonDto(String snils,
                        String firstName,
                        String lastName,
                        String patronymic,
                        LocalDate birthday,
                        Gender gender,
                        PassportDto passport,
                        List<ContactDto> contacts) {
}
