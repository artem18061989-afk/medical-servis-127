package academy.kata.mis.medicalservice.dto.feign;

import lombok.Builder;

@Builder
public record DepartmentChiefAndIoChiefDTO(
        Long id,
        Long chief,
        Long ioChief
) {}
