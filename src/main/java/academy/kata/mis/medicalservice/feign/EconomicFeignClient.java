package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.contract.service.MedicalServiceOrgRequest;
import academy.kata.mis.medicalservice.dto.entity.price.PriceByServiceAndOrgShortDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "economic-service")
public interface EconomicFeignClient {

    @PostMapping("/internal/economic/price/info-by/service-and-org")
    List<PriceByServiceAndOrgShortDto> getPricesByServiceAndOrg(
            @RequestBody MedicalServiceOrgRequest requests);

}
