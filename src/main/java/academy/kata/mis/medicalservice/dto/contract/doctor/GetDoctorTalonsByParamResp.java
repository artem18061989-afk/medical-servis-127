package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.day.DayWithDoctorsDto;

import java.util.List;

public record GetDoctorTalonsByParamResp(long count, List<DayWithDoctorsDto> days) {
}
