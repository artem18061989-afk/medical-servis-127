package academy.kata.mis.medicalservice.dto.entity.talon;

import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import lombok.Builder;

import java.util.List;

@Builder
public record TalonFullInfoDto(
        TalonFullWithShortDocDto talon,
        List<VisitFullDto> visits
) {}
