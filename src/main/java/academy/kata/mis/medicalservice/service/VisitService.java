package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;

import java.util.List;
import java.util.Optional;

public interface VisitService {
    List<Long> findMedicalServiceIdsByVisit(Visit visitId);
    Optional<Visit> findByVisitId(Long visitId);;
    Visit saveVisit(Visit visit);
}
