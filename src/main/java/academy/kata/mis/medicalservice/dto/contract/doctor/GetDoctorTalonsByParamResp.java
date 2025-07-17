package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.day.DoctorWithTalonsShortDto;

import java.util.List;

public record GetDoctorTalonsByParamResp(long count, List<DoctorWithTalonsShortDto> days) {
}
