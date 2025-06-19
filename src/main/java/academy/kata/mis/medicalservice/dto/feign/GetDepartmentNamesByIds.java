package academy.kata.mis.medicalservice.dto.feign;

import lombok.Builder;

import java.util.Map;

@Builder
public record GetDepartmentNamesByIds(Map<Long, String> departmentNames) {
}
