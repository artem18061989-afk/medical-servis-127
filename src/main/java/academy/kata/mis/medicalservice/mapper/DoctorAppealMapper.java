package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortDto;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitShortDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.exception.DoctorNotFoundException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DoctorAppealMapper {
    public GetAppealInfoResp getGetAppealInfoResp(Doctor doctor,
                                                  Long patientId,
                                                  Appeal appeal,
                                                  List<PersonShortDto> personShorts,
                                                  GetEmployeeStatusAndPositionShortDtoResp statusAndPosition) {
        PatientShortDto patientShort = null;
        DoctorShortDto doctorShort = null;
        for (PersonShortDto dto : personShorts) {
            if (dto.personId() == doctor.getPersonId()) {
                doctorShort = DoctorShortDto.builder()
                        .doctorId(doctor.getEmployeeId())
                        .person(dto)
                        .position(statusAndPosition.positionShortDto())
                        .build();
            } else {
                patientShort = PatientShortDto.builder()
                        .patientId(patientId)
                        .person(dto)
                        .build();
            }
        }

        DiseaseDepShortDto diseaseDepShort = getDiseaseDepShortDto(appeal, doctorShort, patientShort);

        Set<Visit> visits = appeal.getVisits();
        List<VisitShortDto> visitShorts = new ArrayList<>();
        for (Visit visit : visits) {
            if (visit.getDoctor().getEmployeeId() == doctor.getEmployeeId()) {
                VisitShortDto visitShort = new VisitShortDto(visit.getId(), visit.getVisitTime(), doctorShort);
                visitShorts.add(visitShort);
            }
        }

        return GetAppealInfoResp.builder()
                .appealId(appeal.getId())
                .appealStatus(appeal.getStatus())
                .patient(patientShort)
                .disease(diseaseDepShort)
                .visits(visitShorts)
                .build();
    }

    private static DiseaseDepShortDto getDiseaseDepShortDto(Appeal appeal, DoctorShortDto doctorShort, PatientShortDto patientShort) {
        if (doctorShort == null) {
            throw new DoctorNotFoundException("Doctor not found in personShortDto list");
        }
        if (patientShort == null) {
            throw new NotFoundException("Patient not found in personShortDto list");
        }

        DiseaseDep diseaseDep = appeal.getDiseaseDep();
        Disease disease = diseaseDep.getDisease();
        return new DiseaseDepShortDto(
                diseaseDep.getId(),
                disease.getDiseaseId(),
                disease.getName(),
                disease.getIdentifier());
    }

    public AppealShortDto getAppealShortDto(Appeal appeal) {
        if (appeal == null) {
            return null;
        }
        return AppealShortDto.builder()
                .appealId(appeal.getId())
                .firstVisit(appeal.getCreateDate())
                .status(appeal.getStatus())
                .disease(getDiseaseDepShortDto(appeal.getDiseaseDep()))
                .build();
    }

    public DiseaseDepShortDto getDiseaseDepShortDto(DiseaseDep diseaseDep) {
        if (diseaseDep == null) {
            return null;
        }
        Disease disease = diseaseDep.getDisease();
        return DiseaseDepShortDto.builder()
                .diseaseDepId(diseaseDep.getId())
                .diseaseId(disease != null ? disease.getDiseaseId() : null)
                .name(disease != null ? disease.getName() : null)
                .identifier(disease != null ? disease.getIdentifier() : null)
                .build();
    }
}