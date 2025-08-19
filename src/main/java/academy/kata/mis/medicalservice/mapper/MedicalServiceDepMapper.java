package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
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
                        return null; // возврат null для исключения из результата
                    }
                    return Optional.ofNullable(service.getMedicalService())
                            .map(medService -> MedicalServiceDepShortDto.builder()
                                    .serviceDepId(service.getId())
                                    .serviceId(medService.getMedicalServiceId())
                                    .name(medService.getName())
                                    .identifier(medService.getIdentifier())
                                    .build())
                            .orElseThrow(() -> {
                                log.error("MedicalService == null для medicalServiceDep id={}", service.getId());
                                return new BusinessValidationException("Недопустимые данные medicalServiceDep: medicalService отсутствует");
                            });
                })
                .orElse(null); // возврат null, если medicalServiceDep null
    }

    public List<MedicalServiceDepShortDto> getMedicalServiceDepShortDtos(Set<MedicalServiceDep> medicalServicesDep) {
        return Optional.ofNullable(medicalServicesDep)
                .map(services -> services.stream()
                        .map(this::getMedicalServiceDepShortDto)
                        .filter(dto -> dto != null) // фильтрация null значений (недоступные услуги)
                        .toList())
                .orElse(List.of());
    }
}