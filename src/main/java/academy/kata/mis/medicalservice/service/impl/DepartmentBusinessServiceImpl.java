package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.DepartmentMapper;
import academy.kata.mis.medicalservice.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DepartmentBusinessServiceImpl implements academy.kata.mis.medicalservice.service.DepartmentBusinessService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final StructureFeignClient structureFeignClient;


    public List<DepartmentShortDto> getDepartmentsWithFreeTalonsByPatientIdAndDatetimeBetween(Long patientId,
                                                                                              LocalDateTime from,
                                                                                              LocalDateTime to) {

        Set<Long> departmentsIds = departmentRepository.
                findDepartmentIdsWithFreeTalonsByPatientIdAndDatetimeBetween(patientId, from, to);
        Map<Long, String> departmentNamesByIds = structureFeignClient.getDepartmentNamesByIds(departmentsIds).departmentNames();

        return departmentMapper.createDepartmentsShortDto(departmentNamesByIds);

    }

}


