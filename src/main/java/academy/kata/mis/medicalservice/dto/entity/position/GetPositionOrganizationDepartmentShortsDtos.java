package academy.kata.mis.medicalservice.dto.entity.position;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import lombok.Builder;

@Builder

public record GetPositionOrganizationDepartmentShortsDtos(long employeeId,
                                                          PositionShortDto position,
                                                          OrganizationDto medicalOrganization,
                                                          DepartmentShortDto department) {
}
