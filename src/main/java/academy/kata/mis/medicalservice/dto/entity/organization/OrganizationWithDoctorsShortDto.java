package academy.kata.mis.medicalservice.dto.entity.organization;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentWithDoctorsDto;
import lombok.Builder;

import java.util.List;

@Builder
public record OrganizationWithDoctorsShortDto(OrganizationShortDto organization,
                                              List<DepartmentWithDoctorsDto> departments) {
}
