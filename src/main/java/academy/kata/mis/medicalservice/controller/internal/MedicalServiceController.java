package academy.kata.mis.medicalservice.controller.internal;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.service.MedicalServiceBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/internal/medical/")
@RequiredArgsConstructor
public class MedicalServiceController {
    private final MedicalServiceBusinessService medicalServiceBusinessService;

    @GetMapping("/visits/scheduled/tomorrow")
    public List<GetVisitTomorrowInfoDto> getTomorrowVisits(){
        return medicalServiceBusinessService.getTomorrowVisits();
    }
    private final DoctorService doctorService;

    @GetMapping("doctors/with/services/for/period")
    public List<DoctorWithVisitsFullInfo> getActiveDoctorsForPeriod(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startTime,
                                                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endTime) {
        return doctorService.getActiveDoctorsForPeriod(startTime.atStartOfDay(), endTime.atStartOfDay());
    }
}
