package academy.kata.mis.medicalservice.kafka.service.impl;

import academy.kata.mis.medicalservice.dto.kafka.GenerateDocument;
import academy.kata.mis.medicalservice.kafka.service.GenerateDocumentProduser;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class GenerateDocumentProduserImp implements GenerateDocumentProduser {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${kafka.producer.topic.report-generate-document}")
    private String documentGenerationTopic;

    @Value("${kafka.producer.topic.report-generate-document-fail}")
    private String documentGenerationFailTopic;

    public GenerateDocumentProduserImp(
            @Qualifier("jsonKafkaTemplate") KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Retryable(
            retryFor = {KafkaException.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 1000, multiplier = 2.0)
    )
    public void sendDocument(GenerateDocument generateDocument) {
        try {

            String key = generateDocument.ownerUserId().toString();

            SendResult<String, Object> result = kafkaTemplate
                    .send(documentGenerationTopic, key, generateDocument)
                    .get(10, TimeUnit.SECONDS); // 10 секунд таймаут

            log.debug("GenerateDocument sent to {} [key={}] at offset {}",
                    documentGenerationTopic, key, result.getRecordMetadata().offset());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Kafka send interrupted", e);
        } catch (java.util.concurrent.TimeoutException e) {
            log.error("Kafka send future timed out for GenerateDocument", e);
            throw new KafkaException("Producer future get timeout", e);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            log.error("Kafka send failed for GenerateDocument", cause);
            if (cause instanceof KafkaException) {
                throw (KafkaException) cause;
            }
            throw new RuntimeException("Non-retryable Kafka error", cause);
        }
    }

    @Recover
    public void recover(Exception e, GenerateDocument generateDocument) {
        log.error("All retry attempts failed for GenerateDocument: organizationId={}, ownerUserId={}",
                generateDocument.organizationId(), generateDocument.ownerUserId(), e);
        try {
            String key = generateDocument.ownerUserId().toString();
            kafkaTemplate.send(documentGenerationFailTopic, key, generateDocument);
            log.warn("GenerateDocument sent to DLT: {}", documentGenerationFailTopic);
        } catch (Exception ex) {
            log.error("Failed to send GenerateDocument to DLT. organizationId={}, ownerUserId={}",
                    generateDocument.organizationId(), generateDocument.ownerUserId());
        }
    }
}