package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;

public interface AppealBusinessService {
    GetAppealInfoResp getAppealInfo(Doctor doctor, Patient patient, Appeal appeal);

    Appeal getAppealById(Long appealId);
}
