package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import lombok.Builder;

@Builder
public record GetEmployeeStatusAndPositionShortDtoResp(EmployeeStatus status, PositionShortDto positionShortDto) {
}
