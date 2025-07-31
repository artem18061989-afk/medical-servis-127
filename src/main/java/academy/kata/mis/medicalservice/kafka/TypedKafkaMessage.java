package academy.kata.mis.medicalservice.kafka;

public record TypedKafkaMessage<T>(String type, T payload) {
}