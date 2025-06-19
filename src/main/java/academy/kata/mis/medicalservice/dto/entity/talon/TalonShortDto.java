package academy.kata.mis.medicalservice.dto.entity.talon;

import lombok.Builder;

import java.time.LocalTime;

@Builder
public record TalonShortDto(long id,
                            LocalTime time,
                            boolean isAssigned) {
}
