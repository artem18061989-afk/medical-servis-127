package academy.kata.mis.medicalservice.dto.contract.request.chief;

import academy.kata.mis.medicalservice.model.enums.UsableStatus;

public record CreateOrUpdateDiseaseDepRequest(Long doctorId,
                                              Long diseaseId,
                                              UsableStatus usableStatus) {
}
