package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.model.entity.Talon;

public interface TalonBusinessService {
    GetTalonInfoResp getTalonFullInfo(Talon talon);
}
