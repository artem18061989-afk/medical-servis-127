package academy.kata.mis.medicalservice.dto.entity.appeal;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealFullInfoResp;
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

    public static AppealFullInfoDto from(GetAppealFullInfoResp source) {
        if (source == null) {
            return null;
        }
        return new AppealFullInfoDto(
                source.appealId(),
                source.appealStatus(),
                source.patient(),
                source.disease(),
                source.visits() != null ? List.copyOf(source.visits()) : List.of()
        );
    }
}