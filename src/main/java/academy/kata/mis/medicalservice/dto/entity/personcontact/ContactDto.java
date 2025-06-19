package academy.kata.mis.medicalservice.dto.entity.personcontact;

import academy.kata.mis.medicalservice.model.enums.ContactType;
import lombok.Builder;

@Builder
public record ContactDto(ContactType contactType, String value) {
}
