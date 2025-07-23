package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.patient.GetDepartmentsResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.service.PatientDepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientDepartmentServiceImpl implements PatientDepartmentService {

    private final StructureFeignClient structureFeignClient;
    private final TalonServiceImpl talonService;


    @Override
    public GetDepartmentsResp getDepartmentsWithFreeTalons(Patient patient) {
        Set<Department> medDepartments = patient.getMedicalOrganization().getDepartments();

        Set<Long> departmentsWithFreeTalons = medDepartments.stream()
                .filter(department -> department.getDoctors().stream()
                        .anyMatch(doc -> doc.getTalons().stream()
                                .anyMatch(talonService::isValidFreeTalon)))
                .map(Department::getDepartmentId)
                .collect(Collectors.toSet());

        Map<Long, String> departmentNames = structureFeignClient
                .getDepartmentNamesByIds(departmentsWithFreeTalons)
                .departmentNames();

        List<DepartmentShortDto> departmentShortDtos = departmentNames.entrySet().stream()
                .map(entry -> new DepartmentShortDto(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());

        return new GetDepartmentsResp(departmentShortDtos);
    }

}
