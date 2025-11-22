package academy.kata.mis.medicalservice.dto.contract.service;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import org.springframework.stereotype.Component;

@Component
public class MedicalServiceDepConverter {
    public MedicalServiceDepShortDto toShortDto(MedicalServiceDep msd) {
        return MedicalServiceDepShortDto.builder()
                .name(msd.getMedicalService().getName())
                .build();
    }
}
