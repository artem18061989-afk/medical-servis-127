package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.repository.MedicalServiceDepRepository;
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
    private final MedicalServiceDepRepository medicalServiceDepRepository;

    @Override
    public List<MedicalServiceDep> findMedicalServiceDepsById(List<Long> ids) {
        return medicalServiceDepRepository.findAllByIdWithDepartment(ids);
    }

    @Override
    public Optional<Visit> findByVisitId(Long visitId) {
        return visitRepository.findById(visitId);
    }

    @Override
    public List<Long> findMedicalServiceIdsByVisit(Visit visitId) {
        return null;
    }
    @Override
    public Visit saveVisit(Visit visit) {
        return visitRepository.save(visit);
    }
}
