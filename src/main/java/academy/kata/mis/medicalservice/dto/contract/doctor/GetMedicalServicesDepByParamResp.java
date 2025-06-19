package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepDto;
import lombok.Builder;

import java.util.List;

public record GetMedicalServicesDepByParamResp(long count, List<MedicalServiceDepDto> services) {

}
