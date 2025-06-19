package academy.kata.mis.medicalservice.dto.entity.position;

import lombok.Builder;

@Builder
public record PositionShortDto(long id,
                               String name) {
}
