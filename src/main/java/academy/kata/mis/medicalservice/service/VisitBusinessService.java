package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import java.util.List;

public interface VisitBusinessService {
    VisitDto updateVisit(Visit visit, List<MedicalServiceDep> services, boolean closed);
}

