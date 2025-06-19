package academy.kata.mis.medicalservice.dto.entity.day;

import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;

import java.time.LocalDate;
import java.util.List;

public record DateWithTalons(LocalDate date,
                             List<TalonShortDto> talons) {
}
