package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.talon.DailyFreeTalonsDto;

import java.util.List;

public record GetDoctorsTalonsResp(long totalCount, List<DailyFreeTalonsDto> days) {
}
