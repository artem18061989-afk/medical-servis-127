package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortDto;

import java.util.List;

public record GetAppealsByPatientResp(long count, List<AppealShortDto> appeals) {
}
