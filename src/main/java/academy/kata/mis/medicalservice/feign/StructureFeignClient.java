package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorInformationDto;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonWithStructureDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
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

    @GetMapping("/internal/structure/employee/status/doctor")
    GetEmployeeStatusDto getEmployeeStatusByEmployeeId(@RequestParam(name = "employee_id") long employeeId);

    @GetMapping("/internal/structure/employee/status")
    List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(@RequestParam(name = "employee_ids") Set<Long> employeeIds);

    @GetMapping("/internal/structure/organization/address")
    OrganizationDto getOrganizationById(@RequestParam(name = "id") long medOrgId);

    @GetMapping("/internal/structure/doctor/info")
    GetDoctorInformationDto getDoctorInfo(@RequestParam(name = "employee_id") Long employeeId);

    @GetMapping("/internal/structure/organization/by-ids")
    List<OrganizationDto> getOrganizationsByIds(@RequestParam(name = "org_ids") Set<Long> ids);

    @GetMapping("/internal/structure/employee/status/and/position/by/id")
    GetEmployeeStatusAndPositionShortDtoResp getEmployeeStatusAndPositionShortDtoByEmployeeId(@RequestParam(name = "id") long employeeId);

    @GetMapping("/internal/structure/registrar/info")
    GetPositionOrganizationDepartmentShortsDtos getPositionOrganizationDepartmentByEmployeeId(
            @RequestParam(name = "employee_id") long employeeId);

    @GetMapping("/internal/structure/department/departments/by-ids")
    DepartmentDto getDepartmentDtoById(@RequestParam(name = "department_id") long departmentId);

    @GetMapping("/internal/structure/position/name")
    PositionShortDto findPositionShortDtoByEmployeeId(@RequestParam("employeeId") long employeeId);

    @GetMapping("/internal/structure/department/is-chief-or-io")
    boolean isChiefOrIoChief(@RequestParam("employee_id") Long employeeId,
                             @RequestParam("department_id") Long departmentId);

    @GetMapping("/internal/structure/position/is-director-or-chief")
    boolean isDirectorOrIODirector(@RequestParam("doctorId") long doctorId);

    @GetMapping("/internal/structure/position/list-positions")
    List<PersonWithStructureDto> getPositionsShortDto(@RequestParam("persons") List<PersonShortDto> persons);

}
