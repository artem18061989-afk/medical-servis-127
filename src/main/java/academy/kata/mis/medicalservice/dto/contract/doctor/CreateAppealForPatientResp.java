package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;

public record CreateAppealForPatientResp(long appealId,
                                         AppealStatus appealStatus,
                                         PatientShortDto patient,
                                         DiseaseDepShortDto disease) {
}
