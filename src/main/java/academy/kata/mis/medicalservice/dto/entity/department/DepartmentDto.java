package academy.kata.mis.medicalservice.dto.entity.department;

import lombok.Builder;

@Builder
public record DepartmentDto(long id,
                            String name,
                            String address) {
}
