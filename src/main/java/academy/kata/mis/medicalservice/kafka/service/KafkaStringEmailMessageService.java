package academy.kata.mis.medicalservice.kafka.service;

import academy.kata.mis.emailmessageclient.model.enums.MessageType;
import academy.kata.mis.medicalservice.model.enums.ContractName;


public interface KafkaStringEmailMessageService {
    <T> void sendMessageToEmail(T response, ContractName type, Long personID, MessageType messageType);
}
