package academy.kata.mis.medicalservice.dto.entity.visit;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceShortDto;
import lombok.Builder;

import java.util.List;

@Builder
public record VisitWithServiсeDto(long id,
                                  List<MedicalServiceShortDto> medicalService) {
}
