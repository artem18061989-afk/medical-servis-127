package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.repository.VisitRepository;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class VisitServiceImpl implements VisitService {
    private final VisitRepository visitRepository;

    @Override
    public List<Long> findMedicalServiceIdsByVisit(Visit visitId) {
        return visitRepository.findMedicalServiceIdsByVisit(visitId);
    }

    @Override
    public Optional<Visit> findByVisitId(Long visitId) {
        return visitRepository.findById(visitId);
    }
}
