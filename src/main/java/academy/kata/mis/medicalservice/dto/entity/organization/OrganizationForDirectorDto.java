package academy.kata.mis.medicalservice.dto.entity.organization;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentForDirector;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;

import java.util.List;

public record OrganizationForDirectorDto(long id,
                                         String name,
                                         DoctorShortDto director,
                                         DoctorShortDto IoDirector,
                                         List<DepartmentForDirector> departments) {
}
