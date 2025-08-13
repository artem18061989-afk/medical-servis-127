package academy.kata.mis.medicalservice.controller.internal;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/internal/medical/")
@RequiredArgsConstructor
public class MedicalServiceController {
    private final MedicalServiceBusinessService medicalServiceBusinessService;

    @GetMapping("/visits/scheduled/tomorrow")
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits(){
        return medicalServiceBusinessService.getTomorrowVisits();
    }
}
