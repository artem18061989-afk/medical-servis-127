package academy.kata.mis.medicalservice.dto.entity.service;

import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record MedicalServiceDepFullDto(long serviceDepId,
                                       long serviceId,
                                       String name,
                                       String identifier,
                                       BigDecimal money,
                                       UsableStatus usableStatus) {
}
