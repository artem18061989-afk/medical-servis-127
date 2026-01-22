package academy.kata.mis.medicalservice.dto.entity.person;

import lombok.Builder;

@Builder
public record PersonWithStructureDto(Long personId,
                                     Long structureId,
                                     String structureName) {
}
