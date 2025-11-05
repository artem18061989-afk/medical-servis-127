package academy.kata.mis.medicalservice.dto.entity.price;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
public record PriceByServiceAndOrgShortDto(Long medicalServiceId,
                                           BigDecimal money,
                                           LocalDate dateStart,
                                           LocalDate dateEnd
) {
}

