package academy.kata.mis.medicalservice.dto.kafka;

import java.util.Set;

public record OrderCreatedEvent(
        Long orderId,
        Set<Long> appealIds,
        String newStatus
) {}