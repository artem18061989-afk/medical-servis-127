package academy.kata.mis.medicalservice.kafka.service;

import academy.kata.mis.medicalservice.dto.kafka.GenerateDocument;
import academy.kata.mis.medicalservice.dto.request.ReportGenerationRequest;

public interface KafkaReportService {
    void requestReportGeneration(ReportGenerationRequest request);
    void appealReportGeneration(GenerateDocument document);
}
