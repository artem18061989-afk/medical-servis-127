package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentWithDoctorsDaysDto;

import java.util.List;

public record GetDoctorsResp(long count, List<DepartmentWithDoctorsDaysDto> departments) {
}
