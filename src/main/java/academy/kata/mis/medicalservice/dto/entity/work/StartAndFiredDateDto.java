package academy.kata.mis.medicalservice.dto.entity.work;

import lombok.Builder;

import java.time.LocalDate;

@Builder
public record StartAndFiredDateDto(LocalDate startToWork, LocalDate firedDate) {
}
