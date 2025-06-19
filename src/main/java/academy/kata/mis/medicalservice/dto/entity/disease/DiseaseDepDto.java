package academy.kata.mis.medicalservice.dto.entity.disease;

import academy.kata.mis.medicalservice.model.enums.UsableStatus;

public record DiseaseDepDto(long diseaseDepId,
                            long diseaseId,
                            String name,
                            String identifier,
                            UsableStatus usableStatus) {
}
