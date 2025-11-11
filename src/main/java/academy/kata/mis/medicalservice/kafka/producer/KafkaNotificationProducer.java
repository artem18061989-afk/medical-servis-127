package academy.kata.mis.medicalservice.kafka.producer;

import academy.kata.mis.medicalservice.dto.contract.notification.NotificationMessageDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaNotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.producer.topic.notification-topic}")
    private String notificationTopic;

    public void sendNotification(NotificationMessageDto dto) {
        try {
            String payload = objectMapper.writeValueAsString(dto);
            log.debug("Отправка уведомления в Kafka | topic={} | payload={}", notificationTopic, payload);

            kafkaTemplate.send(notificationTopic, payload)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Ошибка при отправке уведомления | topic={} | dto={} | error={}",
                                    notificationTopic, dto, ex.getMessage(), ex);
                        } else {
                            log.debug("Уведомление отправлено | topic={} | partition={} | offset={}",
                                    notificationTopic,
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception e) {
            log.error("Ошибка сериализации NotificationMessageDto: {}", e.getMessage(), e);
            throw new RuntimeException("Ошибка при отправке уведомления", e);
        }
    }
}
