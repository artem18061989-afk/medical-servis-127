package academy.kata.mis.medicalservice.dto.entity.person;

import lombok.Builder;

import java.util.UUID;

@Builder
public record CheckExistingPersonDto(long personId, UUID userId, boolean isExistingPerson) {
}
