package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Visit;

import java.util.List;

public interface VisitService {
    List<Long> findMedicalServiceIdsByVisit(Visit visitId);
}
