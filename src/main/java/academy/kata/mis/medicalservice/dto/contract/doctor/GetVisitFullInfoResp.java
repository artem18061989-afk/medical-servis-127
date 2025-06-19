package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;

import java.util.List;

public record GetVisitFullInfoResp(List<VisitFullDto> visits) {
}
