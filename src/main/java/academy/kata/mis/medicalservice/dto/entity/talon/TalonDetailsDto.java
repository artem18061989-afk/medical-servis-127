package academy.kata.mis.medicalservice.dto.entity.talon;

import java.time.LocalDateTime;

public record TalonDetailsDto(long id,
                              LocalDateTime time,
                              boolean isAssigned,
                              long doctorId) {
}
