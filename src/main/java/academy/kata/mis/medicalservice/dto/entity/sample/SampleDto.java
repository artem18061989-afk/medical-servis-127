package academy.kata.mis.medicalservice.dto.entity.sample;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;

import java.util.List;

public record SampleDto(long id,
                        String name,
                        String description,
                        DiseaseDepShortDto diseaseDep,
                        List<MedicalServiceDepShortDto> medicalServicesDep) {
}
