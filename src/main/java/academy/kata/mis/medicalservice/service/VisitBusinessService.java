package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.entity.Visit;

import java.util.List;
import java.util.Set;

public interface VisitBusinessService {
    List<VisitFullDto> getVisitsFullDto(Set<Visit> visits, DoctorShortDto doctorShortDto);
}
