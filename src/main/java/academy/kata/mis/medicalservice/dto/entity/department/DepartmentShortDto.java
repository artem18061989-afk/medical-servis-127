package academy.kata.mis.medicalservice.dto.entity.department;

import lombok.Builder;

@Builder
public record DepartmentShortDto(long id,
                                 String name) {
}
