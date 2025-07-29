package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitShortDto;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import lombok.Builder;

import java.util.List;

@Builder
public record GetAppealInfoResp(long appealId,
                                AppealStatus appealStatus,
                                PatientShortDto patient,
                                DiseaseDepShortDto disease,
                                List<VisitShortDto> visits) {
}
