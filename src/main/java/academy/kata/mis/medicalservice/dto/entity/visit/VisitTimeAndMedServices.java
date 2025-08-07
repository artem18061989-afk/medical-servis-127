package academy.kata.mis.medicalservice.dto.entity.visit;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceShortDto;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record VisitTimeAndMedServices(LocalDateTime visitTime,
                                      long orderId,
                                      List<MedicalServiceShortDto> medicalServicesDep) {
}
