package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Doctor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DoctorService {
    List<Doctor> findAllByUserIdWithDepAndMed(UUID userId);

    Doctor findDoctorById(long doctorId);

    List<Long> getDoctorsIdsByUserId(UUID userId);

    void validateEmployeeStatus(long doctorId);

    Long getDepartmentIdByDoctorId(long doctorId);

    Doctor getDoctorWithTalonsByIdAndDate(Long doctorId, LocalDate date);
}

