package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.DepartmentMapper;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.repository.DepartmentRepository;
import academy.kata.mis.medicalservice.service.DepartmentBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentBusinessServiceImpl implements DepartmentBusinessService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final StructureFeignClient structureFeignClient;

    @Override
    public GetDepartmentsResp getDepartments(Registrar registrar) {
        GetDepartmentNamesByIds response = structureFeignClient
                .getDepartmentNamesByIds(registrar.getMedicalOrganization()
                        .getDepartments()
                        .stream()
                        .map(Department::getDepartmentId)
                        .collect(Collectors.toSet()));

        List<DepartmentShortDto> departmentDtos = response.departmentNames()
                .entrySet()
                .stream()
                .map(entry -> new DepartmentShortDto(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingLong(DepartmentShortDto::id))
                .toList();

        return new GetDepartmentsResp(departmentDtos);
    }

    @Override
    public List<DepartmentShortDto> getDepartmentsWithFreeTalonsByPatientIdAndDatetimeBetween(Long patientId,
                                                                                              LocalDateTime from,
                                                                                              LocalDateTime to) {

        Set<Long> departmentsIds = departmentRepository.
                findDepartmentIdsWithFreeTalonsByPatientIdAndDatetimeBetween(patientId, from, to);
        Map<Long, String> departmentNamesByIds = structureFeignClient.getDepartmentNamesByIds(departmentsIds).departmentNames();

        return departmentMapper.createDepartmentsShortDto(departmentNamesByIds);

    }

}




