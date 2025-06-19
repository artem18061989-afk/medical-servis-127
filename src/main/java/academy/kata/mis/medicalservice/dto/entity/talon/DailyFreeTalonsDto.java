package academy.kata.mis.medicalservice.dto.entity.talon;

import java.time.LocalDate;
import java.util.List;

public record DailyFreeTalonsDto(
        LocalDate date,
        List<FreeTalonDetailsDto> talons) {}