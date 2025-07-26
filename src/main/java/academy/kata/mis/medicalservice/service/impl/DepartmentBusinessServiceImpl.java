package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.mapper.DepartmentMapper;
import academy.kata.mis.medicalservice.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DepartmentBusinessServiceImpl implements academy.kata.mis.medicalservice.service.DepartmentBusinessService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;


    public List<DepartmentShortDto> getDepartmentsWithFreeTalonsByPatientIdAndDatetimeBetween(Long patientId,
                                                                                              LocalDateTime from,
                                                                                              LocalDateTime to) {
        return departmentMapper.createDepartmentsShortDto(
                departmentRepository.
                        findDepartmentIdsWithFreeTalonsByPatientIdAndDatetimeBetween(patientId, from, to));

    }

}


