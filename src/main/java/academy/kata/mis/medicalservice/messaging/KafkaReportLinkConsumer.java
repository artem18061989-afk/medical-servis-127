package academy.kata.mis.medicalservice.messaging;

import academy.kata.mis.medicalservice.dto.report.DirectorReportLinkDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Сервис для получения ссылки на сохраненный отчёт из send-email-message-topic в Kafka.
 * Позволят DirectorBusinessServiceImpl синхронно вернуть ссылку на PDF несмотря на асинхронные операции с Kafka и другими сервисами.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaReportLinkConsumer {
    private final Map<String, CompletableFuture<URI>> pendingReports = new ConcurrentHashMap<>();

    // метод, вызываемый при получении сообщения из send-email-message-topic в Kafka
    @KafkaListener(
            topics = "${kafka.producer.topic.send-email-message-topic}",
            groupId = "${spring.kafka.consumer.group-id}-report-link",
            containerFactory = "reportLinkListenerContainerFactory" //ссылка на бин KafkaReportLinkConfig
    )
    public void consumeReportLink(DirectorReportLinkDto message) {
        if (!"REPORT_FOR_DIRECTORATE".equals(message.type())) {
            return;
        }

        URI fileUrl = URI.create(message.payload());
        Long personId = message.personId();
        log.debug("Получена ссылка на отчёт для personId={} → {}", personId, fileUrl);

        String key = "report_link_" + personId;
        CompletableFuture<URI> future = pendingReports.remove(key);
        if (future != null) {
            future.complete(fileUrl);
        } else {
            log.warn("Нет ожидающего запроса для personId={}", personId);
        }
    }

    // метод, вызываемый из DirectorBusinessServiceImpl для ожидания ссылки на отчёт
    public CompletableFuture<URI> waitForReportLink(Long doctorId) {
        String key = "report_link_" + doctorId;
        CompletableFuture<URI> future = new CompletableFuture<>();
        pendingReports.put(key, future);
        return future;
    }
}
