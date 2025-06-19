package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentForPatient;
import academy.kata.mis.medicalservice.dto.entity.employee.EmployeeDto;

import java.util.List;

public record GetOrganizationInfoResponse(Long id,
                                          String name,
                                          String address,
                                          EmployeeDto director,
                                          List<DepartmentForPatient> departments) {
}
