package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
public class MedicalServiceDepMapper {
    public MedicalServiceDepShortDto getMedicalServiceDepShortDto(MedicalServiceDep medicalServiceDep) {
        return Optional.ofNullable(medicalServiceDep)
                .map(service -> {
                    if (service.getUsableStatus() != UsableStatus.ENABLE) {
                        log.warn("MedicalServiceDep id={} недоступен (status={})",
                                service.getId(), service.getUsableStatus());
                        throw new BusinessValidationException("Медицинская услуга в шаблоне недоступна");
                    }
                    return Optional.ofNullable(service.getMedicalService())
                            .map(medService -> MedicalServiceDepShortDto.builder()
                                    .serviceDepId(service.getId())
                                    .serviceId(medService.getMedicalServiceId())
                                    .name(medService.getName())
                                    .identifier(medService.getIdentifier())
                                    .build())
                            .orElseThrow(() -> {
                                log.error("Медицинская услуга null для medicalServiceDep id={}", service.getId());
                                return new BusinessValidationException("Недопустимые данные medicalServiceDep: медицинская услуга отсутствует");
                            });
                })
                .orElseThrow(() -> {
                    log.error("MedicalServiceDep null");
                    return new BusinessValidationException("Недопустимые данные шаблона: medicalServiceDep отсутствует");
                });
    }

    public List<MedicalServiceDepShortDto> getMedicalServiceDepShortDtos(Set<MedicalServiceDep> medicalServicesDep) {
        return Optional.ofNullable(medicalServicesDep)
                .map(services -> services.stream()
                        .map(this::getMedicalServiceDepShortDto)
                        .toList())
                .orElseThrow(() -> {
                    log.error("MedicalServicesDep set null");
                    return new BusinessValidationException("Недопустимые данные шаблона: medicalServicesDep отсутствует");
                });
    }

    public MedicalServiceDepDto getMedicalServiceDepDto(MedicalServiceDep medicalServiceDep) {
        MedicalService medicalService = medicalServiceDep.getMedicalService();
        if (medicalService == null) {
            log.error("Медицинская услуга null для medicalServiceDep id={}", medicalServiceDep.getId());
            throw new BusinessValidationException("Недопустимые данные medicalServiceDep: медицинская услуга отсутствует");
        }
        return MedicalServiceDepDto.builder()
                .serviceDepId(medicalServiceDep.getId())
                .serviceId(medicalService.getMedicalServiceId())
                .name(medicalService.getName())
                .identifier(medicalService.getIdentifier())
                .usableStatus(medicalServiceDep.getUsableStatus())
                .build();
    }
}