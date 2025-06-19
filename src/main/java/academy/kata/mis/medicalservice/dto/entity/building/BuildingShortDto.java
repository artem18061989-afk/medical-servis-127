package academy.kata.mis.medicalservice.dto.entity.building;

import lombok.Builder;

@Builder
public record BuildingShortDto(long id,
                               String address) {
}
