package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.service.VisitBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class VisitBusinessServiceImpl implements VisitBusinessService {
    public List<VisitFullDto> getVisitsFullDto(Set<Visit> visits, DoctorShortDto doctorShortDto) {
        List<VisitFullDto> visitFullDto = visits.stream()
                .map(visit -> {
                    List<MedicalServiceDepFullDto> serviceDtos = visit.getMedicalServicesDep().stream()
                            .map(service -> new MedicalServiceDepFullDto(
                                    service.getId(),
                                    service.getMedicalService().getMedicalServiceId(),
                                    service.getMedicalService().getName(),
                                    service.getMedicalService().getIdentifier(),
                                    null,
                                    service.getUsableStatus()
                            ))
                            .toList();

                    return new VisitFullDto(
                            visit.getId(),
                            visit.getVisitTime(),
                            doctorShortDto,
                            serviceDtos
                    );
                })
                .toList();

        return visitFullDto;
    }
}
