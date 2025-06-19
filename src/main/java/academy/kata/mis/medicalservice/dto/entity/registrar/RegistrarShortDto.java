package academy.kata.mis.medicalservice.dto.entity.registrar;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;

public record RegistrarShortDto(long registrarId,
                                PersonShortDto person) {
}
