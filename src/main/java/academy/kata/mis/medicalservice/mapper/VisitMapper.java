package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.entity.Visit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Slf4j
@Component
public class VisitMapper {
    public List<VisitFullDto> getVisitsFullDto(Set<Visit> visits, DoctorShortDto doctorShortDto) {
        return visits.stream()
                .map(visit -> new VisitFullDto(
                        visit.getId(),
                        visit.getVisitTime(),
                        doctorShortDto,
                        visit.getMedicalServicesDep().stream()
                                .map(service -> new MedicalServiceDepFullDto(
                                        service.getId(),
                                        service.getMedicalService().getMedicalServiceId(),
                                        service.getMedicalService().getName(),
                                        service.getMedicalService().getIdentifier(),
                                        null,
                                        service.getUsableStatus()
                                ))
                                .toList()
                ))
                .toList();
    }
}

