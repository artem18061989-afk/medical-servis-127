package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.entity.service.ReportRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "report-service")
public interface ReportFeignClient {

    @PostMapping("/internal/pdf/organisations-report/create-and-save")
    public String createPdfReportAndSendToFileApiService(@RequestBody ReportRequest request);

    @PostMapping("/internal/excel/organisations-report/create-and-save")
    public String createExcelReportAndSendToFileApiService(@RequestBody ReportRequest request);
}
