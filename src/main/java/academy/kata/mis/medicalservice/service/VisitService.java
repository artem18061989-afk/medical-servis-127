package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import org.springframework.data.domain.Slice;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VisitService {
    List<Long> findMedicalServiceIdsByVisit(Visit visitId);
    Optional<Visit> findByVisitId(Long visitId);
    List<MedicalServiceDep> findMedicalServiceDepsById(List<Long> ids);
    Visit saveVisit(Visit visit);
    public Slice<Visit> getVisitsPerTime(List<Long> doctorsId, LocalDate startDate, LocalDate endDate, int page);
}
