package academy.kata.mis.medicalservice.dto.contract.registrar;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;

public record GetCurrentRegistrarInfoResp(long registrarId,
                                          PersonShortDto person,
                                          PositionShortDto position,
                                          OrganizationDto medicalOrganization,
                                          DepartmentShortDto department) {
}
