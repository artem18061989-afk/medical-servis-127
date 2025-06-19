package academy.kata.mis.medicalservice.dto.contract.registrar;

import academy.kata.mis.medicalservice.dto.entity.day.DayWithDoctorsDto;

import java.util.List;

public record GetDaysWithTalonsByParametersResp(List<DayWithDoctorsDto> day) {
}
