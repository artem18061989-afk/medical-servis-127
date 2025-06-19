package academy.kata.mis.medicalservice.dto.entity.service;

import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import lombok.Builder;

@Builder
public record MedicalServiceDepDto(long serviceDepId,
                                   long serviceId,
                                   String name,
                                   String identifier,
                                   UsableStatus usableStatus) {
}
