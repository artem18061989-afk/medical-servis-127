package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class DiseaseDepMapper {

    public DiseaseDepShortDto getDiseaseDepShortDto(DiseaseDep diseaseDep) {
        return Optional.ofNullable(diseaseDep)
                .map(dep -> {
                    Disease disease = Optional.ofNullable(dep.getDisease())
                            .orElseThrow(() -> {
                                log.error("Заболевание null для diseaseDep id={}", dep.getId());
                                return new BusinessValidationException("Недопустимые данные diseaseDep: заболевание отсутствует");
                            });
                    if (dep.getUsableStatus() != UsableStatus.ENABLE || disease.getUsableStatus() != UsableStatus.ENABLE) {
                        log.warn("Заболевание недоступно (diseaseDep id={} status={}, disease id={} status={})",
                                dep.getId(), dep.getUsableStatus(), disease.getDiseaseId(), disease.getUsableStatus());
                        throw new BusinessValidationException("Заболевание в шаблоне недоступно");
                    }
                    Optional.ofNullable(dep.getDepartment())
                            .orElseThrow(() -> {
                                log.error("Отделение null для diseaseDep id={}", dep.getId());
                                return new BusinessValidationException("Недопустимые данные diseaseDep: отделение отсутствует");
                            });
                    return new DiseaseDepShortDto(
                            dep.getId(),
                            disease.getDiseaseId(),
                            disease.getName(),
                            disease.getIdentifier());
                })
                .orElseThrow(() -> {
                    log.error("DiseaseDep == null");
                    return new BusinessValidationException("Недопустимые данные шаблона: diseaseDep отсутствует");
                });
    }
}