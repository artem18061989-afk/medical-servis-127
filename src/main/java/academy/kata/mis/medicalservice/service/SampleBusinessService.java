package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;

public interface SampleBusinessService {
    GetSampleByIdResp getSampleByIdResponse(Long sampleId, Long doctorId);
}