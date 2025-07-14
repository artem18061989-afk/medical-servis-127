package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Doctor;

import java.util.List;
import java.util.UUID;

public interface DoctorService {
    List<Doctor> findAllByUserIdWithDepAndMed(UUID userId);
    Doctor findDoctorById(long doctorId);
    Long getDoctorIdByUserId(UUID authenticatedUserId);
}
