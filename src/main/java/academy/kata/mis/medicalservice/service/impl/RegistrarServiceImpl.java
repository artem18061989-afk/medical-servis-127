package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.RegistrarException;
import academy.kata.mis.medicalservice.repository.DepartmentRepository;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class RegistrarServiceImpl implements RegistrarService {

    private final RegistrarRepository registrarRepository;

    private final StructureFeignClient structureFeignClient;

    private final DepartmentRepository departmentRepository;

    @Override
    public Registrar getRegistrarByEmployeeId(Long registrarId) {
        Registrar registrar = registrarRepository.findById(registrarId)
                .orElseThrow(() -> new RegistrarException("Registrar with id=" + registrarId + " not found!"));

        validateRegistrar(registrar);

        return registrar;
    }

    @Override
    public GetDepartmentsResp getAllDepartments(Long registrarId) {
        Set<Long> departmentsIds = departmentRepository.findDepartmentsByRegistrarId(registrarId);

        GetDepartmentNamesByIds response = structureFeignClient.getDepartmentNamesByIds(departmentsIds);

        List<DepartmentShortDto> departmentDtos = response.departmentNames()
                .entrySet()
                .stream()
                .map(entry -> new DepartmentShortDto(entry.getKey(), entry.getValue()))
                .toList();

        return new GetDepartmentsResp(departmentDtos);
    }

    @Override
    public OrganizationDto getOrganizationDtoByRegistrar(Registrar registrar) {
        return structureFeignClient
                .getOrganizationById(registrar.getMedicalOrganization().getMedicalOrganizationId());
    }

    private void validateRegistrar(Registrar registrar) {
        UUID userId = UUID.fromString(SecurityContextHolder.getContext()
                .getAuthentication()
                .getName());
        if (registrar.getUserId() != userId) {
            throw new RegistrarException("Registrar with UserId=" + userId + " not present!");
        }

        boolean isRegistratorWork = structureFeignClient.getEmployeeStatusByEmployeeIds(
                        Set.of(registrar.getEmployeeId()))
                .stream()
                .anyMatch(elem -> EmployeeStatus.WORK.name().equals(elem.status()));
        if (!isRegistratorWork) {
            throw new RegistrarException("Registrar with id=" + registrar.getEmployeeId() + " was fired!");
        }
    }
}
