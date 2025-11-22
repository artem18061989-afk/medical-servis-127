package academy.kata.mis.medicalservice.dto.contract.notification;

import lombok.Builder;
import java.util.UUID;

@Builder
public record NotificationMessageDto(UUID userId, String message, String service) {}
