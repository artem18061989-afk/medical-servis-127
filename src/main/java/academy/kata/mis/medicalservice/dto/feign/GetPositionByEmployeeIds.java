package academy.kata.mis.medicalservice.dto.feign;

import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;

public record GetPositionByEmployeeIds(Long employeeId, PositionShortDto positionShortDto) {
}
