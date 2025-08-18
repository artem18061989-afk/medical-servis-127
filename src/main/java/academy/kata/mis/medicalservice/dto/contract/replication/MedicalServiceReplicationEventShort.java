package academy.kata.mis.medicalservice.dto.contract.replication;


import academy.kata.mis.medicalservice.model.enums.OperationTypeForMedicalService;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record MedicalServiceReplicationEventShort(
        OperationTypeForMedicalService operationType,
        String identifier,
        String name,
        LocalDateTime dateTime
) {
}
