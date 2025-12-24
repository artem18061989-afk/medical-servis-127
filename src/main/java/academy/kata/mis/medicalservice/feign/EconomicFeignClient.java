package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.contract.service.MedicalServiceOrgRequest;
import academy.kata.mis.medicalservice.dto.entity.price.PriceByServiceAndOrgShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitPriceDateDto;
import academy.kata.mis.medicalservice.dto.entity.service.ReportServicesWithTime;
import academy.kata.mis.medicalservice.dto.entity.service.ServiceReportDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@FeignClient(name = "economic-service")
public interface EconomicFeignClient {

    @PostMapping("/internal/economic/price/info-by/service-and-org")
    List<PriceByServiceAndOrgShortDto> getPricesByServiceAndOrg(
            @RequestBody MedicalServiceOrgRequest requests);



    @GetMapping("/internal/economic/price/price-by-date")
    List<VisitPriceDateDto> getPricesForVisits(
            @RequestParam("ids") List<Long> ids,
            @RequestParam("services") List<Long> services,
            @RequestParam("orgs") List<Long> orgs,
            @RequestParam("dates") List<LocalDate> dates);


    @PostMapping("/internal/economic/price/get-prices-for-services")
    public List<ServiceReportDto> getServicesWithPrices(
            @RequestBody ReportServicesWithTime services);


}
