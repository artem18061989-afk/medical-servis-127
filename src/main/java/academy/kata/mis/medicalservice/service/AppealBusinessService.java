package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealFullInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;

import java.util.List;

public interface AppealBusinessService {
    GetAppealFullInfoForPatientResp getAppealFullInfoForPatient(Appeal appeal);

    GetAppealInfoResp getAppealInfo(Doctor doctor, Patient patient, Appeal appeal, List<PersonShortDto> personShorts, GetEmployeeStatusAndPositionShortDtoResp statusAndPosition);

    GetAppealFullInfoResp getAppealFullInfo(Doctor doctor, Patient patient, Appeal appeal,boolean generatePdf);
}
