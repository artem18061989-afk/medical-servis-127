package academy.kata.mis.medicalservice.kafka.service;

public interface OrderEventConsumer {
    void consumeOrderEvent(String message);
}
