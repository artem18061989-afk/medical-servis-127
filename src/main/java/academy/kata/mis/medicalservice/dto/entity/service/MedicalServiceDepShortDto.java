package academy.kata.mis.medicalservice.dto.entity.service;

import lombok.Builder;

@Builder
public record MedicalServiceDepShortDto(long serviceDepId,
                                        long serviceId,
                                        String name,
                                        String identifier) {
}
