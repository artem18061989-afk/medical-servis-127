package academy.kata.mis.medicalservice.dto.entity.disease;

import lombok.Builder;

@Builder
public record DiseaseDepShortDto(long diseaseDepId,
                                 long diseaseId,
                                 String name,
                                 String identifier) {
}
