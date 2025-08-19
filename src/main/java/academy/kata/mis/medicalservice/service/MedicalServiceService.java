package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MedicalServiceService {
    Optional<MedicalService> findByIdentifier(String identifier);
    void save(MedicalService service);
    List<GetVisitTomorrowInfoDto> getTomorrowVisits(LocalDate date);
}
