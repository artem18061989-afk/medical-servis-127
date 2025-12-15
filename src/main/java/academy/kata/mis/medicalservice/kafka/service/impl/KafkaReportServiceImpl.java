//package academy.kata.mis.medicalservice.kafka.service.impl;
//
//import academy.kata.mis.medicalservice.dto.kafka.GenerateDocument;
//import academy.kata.mis.medicalservice.dto.request.ReportGenerationRequest;
//import academy.kata.mis.medicalservice.kafka.service.KafkaReportService;
//import academy.kata.mis.reportclient.kafka.KafkaGenericClient;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Qualifier;
//import org.springframework.stereotype.Service;
//
// todo mis-117
//
//@Slf4j
//@Service
//public class KafkaReportServiceImpl implements KafkaReportService {
//    @Qualifier("reportKafkaClient")
//    private final KafkaGenericClient<Object> reportKafkaClient;
//
//    public KafkaReportServiceImpl(@Qualifier("reportKafkaClient") KafkaGenericClient<Object> reportKafkaClient) {
//        this.reportKafkaClient = reportKafkaClient;
//    }
//
//    @Override
//    public void requestReportGeneration(ReportGenerationRequest request) {
//        reportKafkaClient.send(request);
//        log.debug("Report generation request sent for doctorId: {}", request.ownerUuid());
//    }
//
//    @Override
//    public void appealReportGeneration(GenerateDocument document) {
//        reportKafkaClient.send(document);
//        log.debug("Report generation request sent for doctorId: {}", document.ownerUserId());
//    }
//}