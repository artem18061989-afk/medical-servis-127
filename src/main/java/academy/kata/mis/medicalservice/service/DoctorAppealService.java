package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;

public interface DoctorAppealService {
    Doctor getDoctorByEmployeeId(Long doctorId);

    Patient getPatientByPersonId(Long patientId);

    Appeal getAppealById(Long appealId);
}
