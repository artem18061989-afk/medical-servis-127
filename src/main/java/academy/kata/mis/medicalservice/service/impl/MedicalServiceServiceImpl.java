package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.repository.MedicalServiceRepository;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.service.MedicalServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MedicalServiceServiceImpl implements MedicalServiceService {
    private final MedicalServiceRepository medicalServiceRepository;
    private final TalonRepository talonRepository;

    @Override
    public Optional<MedicalService> findByIdentifier(String identifier) {
        return medicalServiceRepository.findByIdentifier(identifier);
    }

    @Override
    public void save(MedicalService service) {
        medicalServiceRepository.save(service);
    }

    @Override
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits(LocalDate date) {
        return talonRepository.getTomorrowVisits(date.atStartOfDay(), date.atTime(LocalTime.MAX));
    }
}
