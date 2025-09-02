package academy.kata.mis.medicalservice.kafka.service.impl;

import academy.kata.mis.emailmessageclient.config.EmailMessageClientProperties;
import academy.kata.mis.emailmessageclient.model.enums.MessageType;
import academy.kata.mis.emailmessageclient.service.KafkaEmailMessageClient;
import academy.kata.mis.medicalservice.kafka.TypedKafkaMessage;
import academy.kata.mis.medicalservice.kafka.service.KafkaStringEmailMessageService;
import academy.kata.mis.medicalservice.model.enums.ContractName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaStringEmailMessageServiceImpl implements KafkaStringEmailMessageService {
    private final KafkaEmailMessageClient kafkaEmailMessageClient;
    private final EmailMessageClientProperties properties;

    @Async("taskExecutor")
    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 5000)
    )
    public <T> void sendMessageToEmail(T response, ContractName type, Long personID, MessageType messageType){
        String topic = properties.getSendEmailMessageTopic();
        if (personID == null || personID <= 0) {
            log.debug("[sendMessageToEmail] Impossible to send message to Kafka | personID={},", personID);
            log.debug("Message: {}", response);
            return;
        }
        TypedKafkaMessage<T> kafkaMessage = new TypedKafkaMessage<>(type, personID, response);
        try {
            kafkaEmailMessageClient.sendEmailNotification(String.valueOf(kafkaMessage), messageType);
            log.debug("[Kafka] Message has been sent to kafka topic: {}. Message: {}", topic, kafkaMessage);
        } catch (Exception e) {
            log.error("[Kafka] Failed to send message to Kafka topic: {}. Error: {}", topic, e.getMessage(), e);
            throw e;
        }
    }

    @Recover
    public <T> void recoverSendMessageToEmail(Exception e, T response, ContractName type, Long personID, MessageType messageType) {
        String topic = properties.getSendEmailMessageTopic();
        log.error("[Kafka] Failed to send message to Kafka topic '{}' after retries. Message: {}. Error: {}", topic, response, e.getMessage(), e);
    }
}
