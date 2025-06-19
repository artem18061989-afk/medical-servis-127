package academy.kata.mis.medicalservice.dto.entity.service;

import lombok.Builder;

@Builder
public record MedicalServiceShortDto(long serviceId,
                                     String name,
                                     String identifier) {
}
