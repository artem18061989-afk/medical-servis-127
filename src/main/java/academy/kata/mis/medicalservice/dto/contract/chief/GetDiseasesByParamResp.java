package academy.kata.mis.medicalservice.dto.contract.chief;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseShortDto;

import java.util.List;

public record GetDiseasesByParamResp(long count, List<DiseaseShortDto> diseases) {
}
