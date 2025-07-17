package academy.kata.mis.medicalservice.dto.contract.registrar;

import academy.kata.mis.medicalservice.dto.entity.day.DoctorWithTalonsShortDto;

import java.util.List;

public record GetCurrentDayTalonsResp(List<DoctorWithTalonsShortDto> day) {
}
