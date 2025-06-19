package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;

import java.util.List;

public record GetAppealFullInfoForPatientResp(long appealId,
                                              AppealStatus appealStatus,
                                              PatientShortDto patient,
                                              DiseaseDepShortDto disease,
                                              List<VisitFullDto> visits) {
}
