package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;

import java.time.LocalDateTime;
import java.util.List;

public interface DepartmentBusinessService {

    List<DepartmentShortDto> getDepartmentsWithFreeTalonsByPatientIdAndDatetimeBetween(Long patientId,
                                                                                       LocalDateTime from,
                                                                                       LocalDateTime to);

    ;
}
