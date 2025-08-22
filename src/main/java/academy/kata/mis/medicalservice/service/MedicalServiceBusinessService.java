package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;

import java.util.List;

public interface MedicalServiceBusinessService {
    List<GetVisitTomorrowInfoDto> getTomorrowVisits();
}
