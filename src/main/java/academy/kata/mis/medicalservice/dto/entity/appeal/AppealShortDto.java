package academy.kata.mis.medicalservice.dto.entity.appeal;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record AppealShortDto(long appealId,
                             LocalDate firstVisit,
                             AppealStatus status,
                             DiseaseDepShortDto disease) {
}
