package academy.kata.mis.medicalservice.service.impl;


import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import academy.kata.mis.medicalservice.service.MedicalServiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalServiceBusinessServiceImpl implements MedicalServiceBusinessService {
    private final MedicalServiceService medicalServiceService;

    @Override
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits() {
        return medicalServiceService.getTomorrowVisits(LocalDate.now().plusDays(1));
    }
}
