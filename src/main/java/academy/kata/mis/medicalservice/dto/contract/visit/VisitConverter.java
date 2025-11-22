package academy.kata.mis.medicalservice.dto.contract.visit;

import academy.kata.mis.medicalservice.dto.contract.doctor.DoctorConverter;
import academy.kata.mis.medicalservice.dto.contract.service.MedicalServiceDepConverter;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.model.entity.Visit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VisitConverter {
    private final DoctorConverter doctorConverter;
    private final MedicalServiceDepConverter medicalServiceDepConverter;

    public VisitDto toDto(Visit visit) {
        return VisitDto.builder()
                .visitId(visit.getId())
                .visitTime(visit.getVisitTime())
                .doctor(doctorConverter.toShortDto(visit.getDoctor()))
                .medicalServices(
                        visit.getMedicalServicesDep().stream()
                                .map(medicalServiceDepConverter::toShortDto)
                                .toList()
                )
                .build();
    }
}
