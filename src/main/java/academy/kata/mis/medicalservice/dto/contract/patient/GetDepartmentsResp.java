package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;

import java.util.List;

public record GetDepartmentsResp(List<DepartmentShortDto> departments) {
}
