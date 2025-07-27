package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortDto;

import java.util.List;

public record GetAppealsByPatientResp(Long totalSize, List<AppealShortDto> appeals) {
}
