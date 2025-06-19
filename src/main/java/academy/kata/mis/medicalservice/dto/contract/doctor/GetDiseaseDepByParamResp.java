package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;

import java.util.List;

public record GetDiseaseDepByParamResp(long count, List<DiseaseDepDto> diseases) {
}
