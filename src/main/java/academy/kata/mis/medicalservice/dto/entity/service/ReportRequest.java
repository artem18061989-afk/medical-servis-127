package academy.kata.mis.medicalservice.dto.entity.service;

import java.util.List;

public record ReportRequest(List<ServiceReportDto> services, Long repordOwnerId) {
}
