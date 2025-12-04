package academy.kata.mis.medicalservice.dto.entity.visit;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record VisitPriceDateDto(Long visitId, Long medicalOrg, Long medicalService, LocalDate visitDate, BigDecimal price) {
}
