package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganisationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.model.entity.Registrar;

import java.util.List;

public interface RegistrarService {

    Registrar findByEmployeeId(Long employeeId);

    PersonShortDto getPersonShortDto(Long personId);


    long getMedicalOrganizationId( Long employeeId);

    List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(Long userId);

    GetPositionOrganisationDepartmentShortsDtos getPositionOrganisationDepartmentByEmployeeAndOrganisationIds(Long registarId, long organisationId);

    GetPositionOrganisationDepartmentShortsDtos getPositionOrganisationDepartmentByEmployeeAndOrganisationIds(Long registrarId, Long organisationId);

    boolean existsByEmployeeId(Long registrarId);
}
