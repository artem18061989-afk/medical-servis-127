package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.model.entity.Registrar;

public interface RegistrarService {
    Registrar getRegistrarByEmployeeId(Long registrarId);

    GetDepartmentsResp getAllDepartments(Long registrarId);

    OrganizationDto getOrganizationDtoByRegistrar(Registrar registrar);
}
