package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.repository.PatientRepository;
import academy.kata.mis.medicalservice.service.DoctorAppealService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorAppealServiceImpl implements DoctorAppealService {
    private final DoctorRepository doctorRepository;

    private final PatientRepository patientRepository;

    private final AppealRepository appealRepository;

    @Override
    public Doctor getDoctorByEmployeeId(Long doctor_id) {
        return doctorRepository.getByEmployeeIdWithDepAndOrg(doctor_id);
    }

    @Override
    public Patient getPatientByPersonId(Long patient_id) {
        return patientRepository.getByPatientIdWithOrgAndAppeals(patient_id);
    }

    @Override
    public Appeal getAppealById(Long appeal_id) {
        return appealRepository.getAppealWithDiseaseDepAndDiseasesAndVisitsByAppealId(appeal_id);
    }
}
