package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;

public interface DoctorAppealBusinessService {
    GetAppealInfoResp getAppealInfo(Long appealId, Long doctorId, Long patientId);
}
