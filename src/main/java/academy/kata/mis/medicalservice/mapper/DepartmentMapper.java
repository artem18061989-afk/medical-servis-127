package academy.kata.mis.medicalservice.mapper;


import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DepartmentMapper {

    private final StructureFeignClient structureFeignClient;

    public List<DepartmentShortDto> createDepartmentsShortDto(Set<Long> departmentsIds) {

        Map<Long, String> departmentNamesByIds = structureFeignClient.getDepartmentNamesByIds(departmentsIds).departmentNames();
        List<DepartmentShortDto> departmentsShortDto = new ArrayList<>();

        for (Map.Entry<Long, String> entry : departmentNamesByIds.entrySet()) {
            departmentsShortDto.add(new DepartmentShortDto(entry.getKey(), entry.getValue()));
        }
        return departmentsShortDto;
    }
}
