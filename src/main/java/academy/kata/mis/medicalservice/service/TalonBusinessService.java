package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import java.util.UUID;

public interface TalonBusinessService {
    GetTalonInfoResp getTalonFullInfo(Long talonId, UUID doctorUserId);
}
