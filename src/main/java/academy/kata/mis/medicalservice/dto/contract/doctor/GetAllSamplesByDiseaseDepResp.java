package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.sample.SampleShortDto;


import java.util.List;

public record GetAllSamplesByDiseaseDepResp(List<SampleShortDto> samples) {
}
