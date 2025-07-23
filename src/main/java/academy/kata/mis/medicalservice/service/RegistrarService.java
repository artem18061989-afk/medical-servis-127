package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.model.entity.Registrar;

import java.util.List;

public interface RegistrarService {

    Registrar findByEmployeeId(Long employeeId);

    PersonShortDto getPersonShortDto(Long registrarId);

    long getMedicalOrganizationId(Long employeeId);

    List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(Long employeeId);

    GetPositionOrganizationDepartmentShortsDtos getPositionOrganizationDepartmentByEmployeeId(Long registrarId);

    boolean existsByEmployeeId(Long registrarId);

}
