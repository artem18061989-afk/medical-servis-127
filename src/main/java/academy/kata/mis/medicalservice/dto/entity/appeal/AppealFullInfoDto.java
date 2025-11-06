package academy.kata.mis.medicalservice.dto.entity.appeal;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import lombok.Builder;

import java.util.List;

@Builder
public record AppealFullInfoDto(long appealId,
                                AppealStatus appealStatus,
                                PatientShortDto patient,
                                DiseaseDepShortDto disease,
                                List<VisitFullDto> visits) {
}