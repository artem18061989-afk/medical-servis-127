package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.model.enums.TalonStatusType;

import java.time.LocalDateTime;

public record TalonDto(Long talonId, LocalDateTime datetime, TalonStatusType status) {}
