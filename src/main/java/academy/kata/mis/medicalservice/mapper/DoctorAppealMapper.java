package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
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
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DoctorAppealMapper {
    public GetAppealInfoResp getGetAppealInfoResp(Doctor doctorByEmployeeId,
                                                  Long patientId,
                                                  Appeal appealById,
                                                  List<PersonShortDto> personShortDtos,
                                                  GetEmployeeStatusAndPositionShortDtoResp statusAndPositionShortDtoResp) {
        PatientShortDto patientShortDto = null;
        DoctorShortDto doctorShortDto = null;
        for (PersonShortDto dto : personShortDtos) {
            if (dto.personId() == doctorByEmployeeId.getPersonId()) {
                doctorShortDto = DoctorShortDto.builder()
                        .doctorId(doctorByEmployeeId.getEmployeeId())
                        .person(dto)
                        .position(statusAndPositionShortDtoResp.positionShortDto())
                        .build();
            } else {
                patientShortDto = PatientShortDto.builder()
                        .patientId(patientId)
                        .person(dto)
                        .build();
            }
        }

        // Проверяем, что DTO не null (или выбрасываем исключение)
        DiseaseDepShortDto diseaseDepShortDto = getDiseaseDepShortDto(appealById, doctorShortDto, patientShortDto);

        Set<Visit> visits = appealById.getVisits();
        List<VisitShortDto> visitShortDtos = new ArrayList<>();
        for (Visit visit : visits) {
            if (visit.getDoctor().getEmployeeId() == doctorByEmployeeId.getEmployeeId()) {
                VisitShortDto visitShortDto = new VisitShortDto(visit.getId(), visit.getVisitTime(), doctorShortDto);
                visitShortDtos.add(visitShortDto);
            }
        }

        return GetAppealInfoResp.builder()
                .appealId(appealById.getId())
                .appealStatus(appealById.getStatus())
                .patient(patientShortDto)
                .disease(diseaseDepShortDto)
                .visits(visitShortDtos)
                .build();
    }

    private static DiseaseDepShortDto getDiseaseDepShortDto(Appeal appealById, DoctorShortDto doctorShortDto, PatientShortDto patientShortDto) {
        if (doctorShortDto == null) {
            throw new IllegalStateException("Doctor not found in personShortDto list");
        }
        if (patientShortDto == null) {
            throw new IllegalStateException("Patient not found in personShortDto list");
        }

        DiseaseDep diseaseDep = appealById.getDiseaseDep();
        Disease disease = diseaseDep.getDisease();
        return new DiseaseDepShortDto(
                diseaseDep.getId(),
                disease.getDiseaseId(),
                disease.getName(),
                disease.getIdentifier());
    }
}
