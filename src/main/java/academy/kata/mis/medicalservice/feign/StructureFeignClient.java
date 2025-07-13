package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.dto.feign.GetPositionByEmployeeIds;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;


@FeignClient(name = "structure-service")
public interface StructureFeignClient {

    @GetMapping("/internal/structure/department/names")
    GetDepartmentNamesByIds getDepartmentNamesByIds(@RequestParam(name = "dep_ids") Set<Long> departmentIds);

    @GetMapping("/internal/structure/position/names")
    List<GetPositionByEmployeeIds> getDoctorsPositionsByEmployeeId(@RequestParam(name = "employee_ids") Set<Long> employeeIds);

    @GetMapping("/internal/structure/employee/status")
    List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(@RequestParam(name = "employee_ids") Set<Long> employeeIds);

    @GetMapping("/internal/structure/organization/address")
    OrganizationDto getOrganizationById(@RequestParam(name = "id") long medOrgId);

    @GetMapping("/internal/structure/employee/status/and/position/by/id")
    GetEmployeeStatusAndPositionShortDtoResp getEmployeeStatusAndPositionShortDtoByEmployeeId(@RequestParam(name = "id") long employeeId);
}
