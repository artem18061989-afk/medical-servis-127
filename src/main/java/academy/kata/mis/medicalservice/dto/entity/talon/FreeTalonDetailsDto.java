package academy.kata.mis.medicalservice.dto.entity.talon;

import java.time.LocalDateTime;

public record FreeTalonDetailsDto(
        long id,
        LocalDateTime time,
        boolean isAssigned ,
        long doctorId
) {}
