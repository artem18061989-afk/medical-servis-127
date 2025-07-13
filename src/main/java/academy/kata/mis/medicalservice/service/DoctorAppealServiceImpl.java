package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorAppealServiceImpl implements DoctorAppealService {
    private final DoctorRepository doctorRepository;

    private final PatientRepository patientRepository;

    private final AppealRepository appealRepository;

    @Override
    public Doctor getDoctorByEmployeeId(Long doctorId) {
        return doctorRepository.getByEmployeeIdWithDepAndOrg(doctorId);
    }

    @Override
    public Patient getPatientByPersonId(Long patientId) {
        return patientRepository.getByPatientIdWithOrgAndAppeals(patientId);
    }

    @Override
    public Appeal getAppealById(Long appealId) {
        return appealRepository.getAppealWithDiseaseDepAndDiseasesAndVisitsByAppealId(appealId);
    }
}
