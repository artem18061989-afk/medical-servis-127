package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.service.DoctorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;

    @Override
    public List<Doctor> findAllByUserIdWithDepAndMed(UUID userId) {
        return doctorRepository.findAllByUserIdWithDepAndMed(userId);
    }

    @Override
    public Doctor findDoctorById(long employeeId) {
        return doctorRepository.findDoctorById(employeeId);
    }

    @Override
    public Long getDoctorIdByUserId(UUID authenticatedUserId) {
        return doctorRepository.findDoctorIdByUserId(authenticatedUserId);
    }
}