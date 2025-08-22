package academy.kata.mis.medicalservice.processor;

import academy.kata.mis.medicalservice.dto.contract.replication.MedicalServiceReplicationEventShort;
import academy.kata.mis.medicalservice.model.enums.OperationTypeForMedicalService;

public interface MedicalEventProcessor {
    void processEvent(OperationTypeForMedicalService operation, MedicalServiceReplicationEventShort event);
}

