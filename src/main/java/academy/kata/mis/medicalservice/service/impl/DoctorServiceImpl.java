package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortInfoDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithVisitsFullInfo;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitTimeAndMedServices;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.DoctorNotFoundException;
import academy.kata.mis.medicalservice.model.exception.EmployeeStatusException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService {
    private final DoctorRepository doctorRepository;
    private final StructureFeignClient structureFeignClient;

    @Override
    public List<Doctor> findAllByUserIdWithDepAndMed(UUID userId) {
        return doctorRepository.findAllByUserIdWithDepAndMed(userId);
    }

    @Override
    public Doctor findDoctorById(long employeeId) {
        Doctor doctor = doctorRepository.findDoctorById(employeeId);
        if (doctor == null) throw new NotFoundException("Doctor not found");
        return doctor;
    }

    @Override
    public Optional<Doctor> findDoctorByEmployeeId(Long employeeId) {
        return doctorRepository.findById(employeeId);
    }

    @Override
    public List<Long> getDoctorsIdsByUserId(UUID userId) {
        List<Long> doctorsIds = doctorRepository.findDoctorsIdsByUserId(userId);
        if (doctorsIds.isEmpty()) {
            log.error("No doctor found for userId: {}", userId);
            throw new NotFoundException("Doctor not found");
        }
        return doctorsIds;
    }

    @Override
    public Long getDepartmentIdByDoctorId(long doctorId) {
        Long departmentId = doctorRepository.findDepartmentIdByEmployeeId(doctorId);
        if (departmentId == null) {
            log.error("Doctor or department with doctor id: {} not found", doctorId);
            throw new NotFoundException("Department or doctor not found");
        }
        return departmentId;
    }

    @Override
    public void validateEmployeeStatus(long doctorId) {

        GetEmployeeStatusDto employeeStatusDto = structureFeignClient
                .getEmployeeStatusByEmployeeIds(Set.of(doctorId)).stream().findFirst().orElseThrow(
                        () -> new NotFoundException("Employee dto not found")
                );

        if (!EmployeeStatus.WORK.name().equals(employeeStatusDto.status())) {
            log.error("Invalid employee status for doctorId: {}, status: {}", doctorId, employeeStatusDto.status());
            throw new EmployeeStatusException("Invalid employee status. Employee status must be WORK");
        }
    }

    @Override
    public void validateDoctorPositionIsDirectorOrIODirector(long doctorId) {
        boolean isDirectorOrIODirector = structureFeignClient.isDirectorOrIODirector(doctorId);

        if (!isDirectorOrIODirector) {
            log.error("Doctor with id {} is not a Director or IO Director", doctorId);
            throw new EmployeeStatusException(
                    "Invalid employee position. Doctor must be DIRECTOR or CHIEF_DOCTOR"
            );
        }
    }

    @Override
    public Doctor getDoctorByEmployeeIdWithMedOrg(Long doctorId) {
        return doctorRepository.getByEmployeeIdWithMedOrg(doctorId);
    }

    @Override
    public List<DoctorWithVisitsFullInfo> getActiveDoctorsForPeriod(LocalDateTime startTime, LocalDateTime endTime) {
        List<Doctor> doctors = doctorRepository.getActiveDoctorsForPeriod(startTime, endTime);
        return doctors.stream().map(doctor -> {
            Set<VisitTimeAndMedServices> visitDtos = doctor.getVisits().stream().map(visit -> {
                List<MedicalServiceShortDto> serviceShortDtos = visit.getMedicalServicesDep().stream()
                        .map(service -> MedicalServiceShortDto.builder()
                                .serviceId(service.getMedicalService().getMedicalServiceId())
                                .identifier(service.getMedicalService().getIdentifier())
                                .name(service.getMedicalService().getName())
                                .build()).toList();
                return VisitTimeAndMedServices.builder()
                        .visitTime(visit.getVisitTime())
                        .orderId(visit.getAppeal().getOrderId())
                        .medicalServicesDep(serviceShortDtos)
                        .build();
            }).collect(Collectors.toSet());
            return DoctorWithVisitsFullInfo.builder()
                    .employeeId(doctor.getEmployeeId())
                    .personId(doctor.getPersonId())
                    .departmentId(doctor.getDepartment().getDepartmentId())
                    .medicalOrganizationId(doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId())
                    .visits(visitDtos)
                    .build();
        }).toList();
    }

    @Override
    public List<DoctorShortInfoDto> getDoctorShortInfo(LocalDateTime startDate, LocalDateTime endDate) {

        List<Doctor> doctors = doctorRepository.getActiveDoctorsForPeriodWithVisits(startDate, endDate);

        return doctors.stream()
                .map(this::convertToDoctorShortInfoDto)
                .collect(Collectors.toList());
    }

    private DoctorShortInfoDto convertToDoctorShortInfoDto(Doctor doctor) {
        Set<Long> visitIds = doctor.getVisits().stream()
                .map(Visit::getId)
                .collect(Collectors.toSet());

        DoctorShortInfoDto doc = DoctorShortInfoDto.builder()
                .uuid(doctor.getUserId())
                .orgId(doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId())
                .employeeId(doctor.getEmployeeId())
                .personId(doctor.getPersonId())
                .departmentId(doctor.getDepartment().getDepartmentId())
                .visitsId(visitIds)
                .build();
        System.out.println(doc);
        return doc;
    }

    @Override
    public Doctor getDoctorWithDepartmentAndMedicalOrganization(Long doctorId) {
        return doctorRepository.findWithDepartmentAndMedicalOrganization(doctorId)
                .orElseThrow(() -> new DoctorNotFoundException("Doctor not found with id: " + doctorId));
    }

    public List<Doctor> findAllByDepartmentId(Long departmentId) {
        return doctorRepository.findAllByDepartmentId(departmentId);
    }

    @Override
    public boolean existByDoctorId(Long doctorId) {
        return doctorRepository.existsByEmployeeId(doctorId);
    }
}