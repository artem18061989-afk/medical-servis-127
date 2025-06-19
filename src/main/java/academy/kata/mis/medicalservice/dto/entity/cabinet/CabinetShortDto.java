package academy.kata.mis.medicalservice.dto.entity.cabinet;

import lombok.Builder;

@Builder
public record CabinetShortDto(long id,
                              String number) {
}
