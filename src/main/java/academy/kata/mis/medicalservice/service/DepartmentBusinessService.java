package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.model.entity.Registrar;

import java.time.LocalDateTime;
import java.util.List;

public interface DepartmentBusinessService {

    GetDepartmentsResp getDepartments(Registrar registrar);

    List<DepartmentShortDto> getDepartmentsWithFreeTalonsByPatientIdAndDatetimeBetween(Long patientId,
                                                                                       LocalDateTime from,
                                                                                       LocalDateTime to);

    ;
}
