package academy.kata.mis.medicalservice.dto.entity.department;

import academy.kata.mis.medicalservice.dto.entity.employee.EmployeeDto;

public record DepartmentForPatient(Long id,
                                   String name,
                                   EmployeeDto chief) {
}
