package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import jakarta.persistence.EntityNotFoundException;

import java.security.Principal;


public interface RegistrarBusinessService {
    GetCurrentUserRegistrarsResp getActiveRegistrars(UUID userId);

    GetCurrentRegistrarInfoResp getCurrentRegistrarInfoResp(Long registrarId);

    PersonShortDto getPersonShortDto(Long registrarId);

    List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(Long employeeId);

    GetPositionOrganizationDepartmentShortsDtos getPositionOrganizationDepartmentByEmployeeId(Long registrarId);

}
