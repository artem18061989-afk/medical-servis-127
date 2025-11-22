package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.visit.VisitConverter;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.service.VisitBusinessService;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitBusinessServiceImpl implements VisitBusinessService {

    private final VisitService visitService;
    private final VisitConverter visitConverter;

    @Override
    public VisitDto updateVisit(Visit visit, List<MedicalServiceDep> services, boolean closed) {
        visit.setMedicalServicesDep(services);
        Appeal appeal = visit.getAppeal();
        if (closed) {
            appeal.setStatus(AppealStatus.CLOSED);
        } else {
            appeal.setStatus(AppealStatus.OPEN);
        }
        visitService.saveVisit(visit);
        return visitConverter.toDto(visit);
    }
}