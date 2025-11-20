package academy.kata.mis.medicalservice.dto.kafka;

import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;

import java.io.Serializable;
import java.util.UUID;

@Builder
public record GenerateDocument(
        UUID ownerUserId,
        Long organizationId,
        JsonNode payload,
        String requestName)
        implements Serializable {
}