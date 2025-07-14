package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;

public interface DoctorAppealBusinessService {
    GetAppealInfoResp getAppealInfo(Long appeal_id, Long doctor_id, Long patient_id);
}
