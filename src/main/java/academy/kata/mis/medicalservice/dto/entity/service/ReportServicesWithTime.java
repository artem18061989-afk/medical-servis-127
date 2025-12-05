package academy.kata.mis.medicalservice.dto.entity.service;

import java.time.LocalDate;
import java.util.List;

public record ReportServicesWithTime(List<ServiceShortDto> services, LocalDate startDate, LocalDate endDate) {}
