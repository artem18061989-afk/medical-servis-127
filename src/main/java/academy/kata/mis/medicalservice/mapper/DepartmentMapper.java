package academy.kata.mis.medicalservice.mapper;


import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DepartmentMapper {


    public List<DepartmentShortDto> createDepartmentsShortDto(Map<Long, String> departmentNamesByIds) {

        List<DepartmentShortDto> departmentsShortDto = new ArrayList<>();

        for (Map.Entry<Long, String> entry : departmentNamesByIds.entrySet()) {
            departmentsShortDto.add(new DepartmentShortDto(entry.getKey(), entry.getValue()));
        }
        return departmentsShortDto;
    }
}
