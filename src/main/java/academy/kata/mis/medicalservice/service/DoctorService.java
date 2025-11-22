package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortInfoDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithVisitsFullInfo;
import academy.kata.mis.medicalservice.model.entity.Doctor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorService {
    List<Doctor> findAllByUserIdWithDepAndMed(UUID userId);

    Optional<Doctor> findDoctorByEmployeeId(Long employeeId);

    Doctor findDoctorById(long doctorId);

    List<Long> getDoctorsIdsByUserId(UUID userId);

    void validateEmployeeStatus(long doctorId);

    Long getDepartmentIdByDoctorId(long doctorId);

    Doctor getDoctorByEmployeeIdWithMedOrg(Long doctorId);

    List<DoctorWithVisitsFullInfo> getActiveDoctorsForPeriod(LocalDateTime startInc, LocalDateTime endInc);

    Doctor getDoctorWithDepartmentAndMedicalOrganization(Long doctorId);

    List<DoctorShortInfoDto> getDoctorShortInfo (LocalDateTime start, LocalDateTime end);

    List<Doctor> findAllByDepartmentId(Long departmentId);

    boolean existByDoctorId(Long doctorId);

    void validateDoctorPositionIsDirectorOrIODirector(long doctorId);
}