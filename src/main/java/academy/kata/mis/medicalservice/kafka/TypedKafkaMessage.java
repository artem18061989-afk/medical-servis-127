package academy.kata.mis.medicalservice.kafka;

import academy.kata.mis.medicalservice.model.enums.ContractName;

public record TypedKafkaMessage<T>(ContractName type, Long personId, T payload) {
}