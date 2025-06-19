package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.entity.building.BuildingShortDto;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetDepartmentNamesByIds;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.dto.feign.GetPositionByEmployeeIds;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.repository.query.Param;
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

    @GetMapping("/internal/structure/position/name")
    PositionShortDto getDoctorsPositionByEmployeeId(@RequestParam(name = "employee_id") long employeeId);

    @GetMapping("/internal/structure/employee/status/doctor")
    GetEmployeeStatusDto getEmployeeStatusByEmployeeId(@RequestParam(name = "employee_id") long employeeId);

    @GetMapping("/internal/structure/employee/status")
    List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(@RequestParam(name = "employee_ids") Set<Long> employeeIds);

    @GetMapping("/internal/structure/organization/address")
    OrganizationDto getOrganizationById(@RequestParam(name = "id") long medOrgId);

    @GetMapping("/internal/structure/cabinet/number")
    CabinetShortDto findCabinetByPositionId (@RequestParam("positionId") Long positionId);

    @GetMapping("/internal/structure/building/building")
    BuildingShortDto findBuildingByCabinetId (@RequestParam("positionId") Long cabinetId);

}
