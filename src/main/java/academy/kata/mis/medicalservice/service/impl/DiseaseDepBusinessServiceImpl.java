package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDiseaseDepByParamResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Department;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DiseaseOrder;
import academy.kata.mis.medicalservice.model.exception.EmployeeStatusException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.DiseaseDepRepository;
import academy.kata.mis.medicalservice.repository.DoctorRepository;
import academy.kata.mis.medicalservice.service.DiseaseDepBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiseaseDepBusinessServiceImpl implements DiseaseDepBusinessService {

    private final DiseaseDepRepository depRepository;
    private final DoctorRepository doctorRepository;
    private final StructureFeignClient structureFeignClient;

    @Override
    public GetDiseaseDepByParamResp getDiseaseDepByParam(int page,
                                                         int size,
                                                         long doctorId,
                                                         String diseaseName,
                                                         String identifier,
                                                         List<DiseaseOrder> order,
                                                         UsableStatus usableStatus) {
        validateEmployeeStatus(doctorId);
        Long departmentId = getDepartmentIdByDoctorId(doctorId);
        Page<DiseaseDepDto> diseasePage = fetchDiseasePage(departmentId, page, size,
                diseaseName, identifier, usableStatus, order);
        return new GetDiseaseDepByParamResp(diseasePage.getTotalElements(), diseasePage.getContent());
    }

    private void validateEmployeeStatus(long doctorId) {

        GetEmployeeStatusDto employeeStatusDto = structureFeignClient
                .getEmployeeStatusByEmployeeIds(Set.of(doctorId)).stream().findFirst().orElseThrow(
                        () -> new IllegalStateException("Employee dto not found")
                );

        if (!EmployeeStatus.WORK.name().equals(employeeStatusDto.status())) {
            log.error("Invalid employee status for doctorId: {}, status: {}", doctorId, employeeStatusDto.status());
            throw new EmployeeStatusException("Invalid employee status. Employee status must be WORK");
        }
    }

    private Long getDepartmentIdByDoctorId(Long doctorId) {
        Doctor doctor = doctorRepository.findByEmployeeId(doctorId);
        if (doctor == null) {
            log.error("Doctor with id:{} not found", doctorId);
            throw new NotFoundException("Doctor not found");
        }

        Department department = doctor.getDepartment();

        return department.getDepartmentId();
    }

    private Page<DiseaseDepDto> fetchDiseasePage(Long departmentId, int page, int size,
                                                 String diseaseName, String identifier,
                                                 UsableStatus usableStatus,
                                                 List<DiseaseOrder> order) {
        Sort sort = buildSort(order);
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        return depRepository.findByFilters(departmentId,
                diseaseName, identifier, usableStatus, pageable);
    }

    private Sort buildSort(List<DiseaseOrder> order) {
        if (order == null || order.isEmpty()) {
            return Sort.by(Sort.Order.asc("disease.name"));
        }

        List<Sort.Order> orders = order.stream()
                .map(DiseaseOrder::toSortOrder)
                .toList();
        return Sort.by(orders);
    }
}
