package academy.kata.mis.medicalservice.messaging;

import academy.kata.mis.medicalservice.dto.report.DirectorReportLinkDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaReportLinkConsumer {

    private final Map<String, CompletableFuture<URI>> pendingReports = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(
            topics = "${kafka.producer.topic.send-email-message-topic}",
            groupId = "${spring.kafka.consumer.group-id}-report-link",
            containerFactory = "reportLinkListenerContainerFactory"
    )
    public void consumeReportLink(String messageJson) {
        try {
            // 1. ЧИТАЕМ RAW JSON
            JsonNode root = objectMapper.readTree(messageJson);

            JsonNode typeNode = root.get("type");
            if (typeNode == null) {
                log.debug("Пропуск сообщения: отсутствует поле type");
                return;
            }

            String type = typeNode.asText();
            if (!"REPORT_FOR_DIRECTORATE".equals(type)) {
                log.debug("Пропуск сообщения type={}, оно не относится к отчётам", type);
                return;
            }

            // 2. ДЕСЕРИАЛИЗУЕМ ТОЛЬКО ЕСЛИ type ПРАВИЛЬНЫЙ
            DirectorReportLinkDto message = objectMapper.treeToValue(root, DirectorReportLinkDto.class);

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

        } catch (Exception e) {
            log.error("Ошибка обработки сообщения из Kafka: {}", e.getMessage());
        }
    }

    public CompletableFuture<URI> waitForReportLink(Long doctorId) {
        String key = "report_link_" + doctorId;
        CompletableFuture<URI> future = new CompletableFuture<>();
        pendingReports.put(key, future);
        return future;
    }
}
