package academy.kata.mis.medicalservice.dto.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;

import java.util.UUID;

@Builder
public record GenerateDocument(
        Long organizationId,
        UUID ownerUserId,
        JsonNode payload) {
}