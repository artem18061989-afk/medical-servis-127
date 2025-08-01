package academy.kata.mis.medicalservice.processor;

import academy.kata.mis.medicalservice.dto.contract.replication.MedicalServiceReplicationEventShort;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.model.enums.OperationTypeForMedicalService;
import academy.kata.mis.medicalservice.repository.MedicalServiceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

import static academy.kata.mis.medicalservice.model.enums.UsableStatus.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaMedicalEventProcessor implements MedicalEventProcessor {
    private final MedicalServiceRepository serviceRepository;

    @Override
    public void processEvent(OperationTypeForMedicalService operation, MedicalServiceReplicationEventShort event) {
        switch (operation) {
            case ADD_MEDICAL_SERVICE:
                addOrUpdateService(event);
                break;
            case DISABLE_MEDICAL_SERVICE:
                disableService(event);
                break;
            default:
                log.warn("Unknown operation type: {}", operation);
        }
    }

    private void addOrUpdateService(MedicalServiceReplicationEventShort event) {
        serviceRepository.findByIdentifier(event.identifier())
                .ifPresentOrElse(service ->
                                updateExistingService(service, event),
                        () -> createNewService(event));

    }

    private void createNewService(MedicalServiceReplicationEventShort event) {
        MedicalService service = new MedicalService();
        service.setIdentifier(event.identifier());
        service.setName(event.name());
        service.setUsableStatus(ENABLE);
        service.setCreate(LocalDateTime.now());
        service.setUpdate(LocalDateTime.now());
        //отсутствует информация о медицинских департаментах в ивенте
        serviceRepository.save(service);
        log.info("Created new service: {}", event.identifier());
    }

    private void updateExistingService(MedicalService service, MedicalServiceReplicationEventShort event) {
        service.setName(event.name());
        service.setIdentifier(event.identifier());
        service.setUsableStatus(ENABLE);
        service.setUpdate(LocalDateTime.now());
        serviceRepository.save(service);
        log.info("Updated service: {}", event.identifier());
    }

    private void disableService(MedicalServiceReplicationEventShort event) {
        serviceRepository.findByIdentifier(event.identifier())
                .ifPresent(service -> {
                    service.setName(event.name());
                    service.setUsableStatus(DISABLE);
                    service.setUpdate(LocalDateTime.now());
                    serviceRepository.save(service);
                    log.info("Disabled service: {}", event.identifier());
                });
    }
}

