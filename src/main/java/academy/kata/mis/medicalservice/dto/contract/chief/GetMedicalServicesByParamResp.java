package academy.kata.mis.medicalservice.dto.contract.chief;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceShortDto;

import java.util.List;

public record GetMedicalServicesByParamResp(long count, List<MedicalServiceShortDto> services) {
}
