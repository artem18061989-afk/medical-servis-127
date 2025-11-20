package academy.kata.mis.medicalservice.dto.report;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.net.URI;

public record DirectorReportLinkDto(
        @JsonProperty("type") String type,
        @JsonProperty("personId") Long personId,
        @JsonProperty("payload") String payload
) {
    public URI payloadUri() {
        return URI.create(payload);
    }
}
