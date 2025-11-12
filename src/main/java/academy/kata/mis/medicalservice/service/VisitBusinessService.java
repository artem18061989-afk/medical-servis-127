package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.visit.UpdateVisitReq;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.model.entity.Visit;
;import java.util.UUID;

public interface VisitBusinessService {
    Visit updateVisit(UpdateVisitReq request, UUID currentUserId);

    VisitDto toDto(Visit visit);
}

