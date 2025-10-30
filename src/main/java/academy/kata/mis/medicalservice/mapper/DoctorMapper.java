package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.doctor.DoctorIdentityDto;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentWithDoctorsDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithTalonsShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithDoctorsShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetOrganizationNamesWithIds;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class DoctorMapper {
    //todo вырезать фейгн клиент из маппера
    private final PersonFeignClient personFeignClient;

    public OrganizationWithDoctorsShortDto createOrganizationWithDoctorsShortDto(
            long organizationId,
            Map<Long, List<Doctor>> departmentDoctors,
            GetOrganizationNamesWithIds organizationNamesWithIds,
            Map<Long, String> departmentNames,
            Map<Long, PositionShortDto> positions) {
        List<DepartmentWithDoctorsDto> departmentWithDoctorsDtos = departmentDoctors.entrySet().stream()
                .map(departmentEntry -> createDepartmentWithDoctorsDto(
                        departmentEntry.getKey(),
                        departmentEntry.getValue(),
                        departmentNames,
                        positions
                ))
                .toList();

        String organizationName = organizationNamesWithIds.organizationNamesWithIds().stream()
                .filter(org -> org.id() == organizationId)
                .map(OrganizationShortDto::name)
                .findFirst()
                .orElse("Unknown Organization");

        return OrganizationWithDoctorsShortDto.builder()
                .organization(createOrganizationShortDto(organizationId, organizationName))
                .departments(departmentWithDoctorsDtos)
                .build();
    }

    public DepartmentWithDoctorsDto createDepartmentWithDoctorsDto(
            long departmentId,
            List<Doctor> doctors,
            Map<Long, String> departmentNames,
            Map<Long, PositionShortDto> positions) {
        List<DoctorShortDto> doctorDtos = doctors.stream()
                .map(doctor -> DoctorShortDto.builder()
                        .person(personFeignClient.getPersonShortDto(doctor.getPersonId()))
                        .doctorId(doctor.getEmployeeId())
                        .position(positions.get(doctor.getEmployeeId()))
                        .build())
                .toList();
        return DepartmentWithDoctorsDto.builder()
                .department(DepartmentShortDto.builder()
                        .id(departmentId)
                        .name(departmentNames.get(departmentId))
                        .build())
                .doctors(doctorDtos)
                .build();
    }

    public OrganizationShortDto createOrganizationShortDto(Long organizationId, String organizationName) {
        return OrganizationShortDto.builder()
                .id(organizationId)
                .name(organizationName)
                .build();
    }

    public List<OrganizationWithDoctorsShortDto> buildOrganizationDtos(
            Map<Long, Map<Long, List<Doctor>>> groupedDoctors,
            GetOrganizationNamesWithIds organizationNamesWithIds,
            Map<Long, String> departmentNames,
            Map<Long, PositionShortDto> positions) {
        return groupedDoctors.entrySet().stream()
                .map(entry -> createOrganizationWithDoctorsShortDto(
                        entry.getKey(),
                        entry.getValue(),
                        organizationNamesWithIds,
                        departmentNames,
                        positions
                ))
                .toList();
    }

    public DoctorWithTalonsShortDto createDoctorWithTalonsShort(Doctor doctor,
                                                                List<TalonShortDto> talons,
                                                                PositionShortDto positionShortDto,
                                                                PersonShortDto personShortDto) {
        DoctorShortDto doctorShortDto = DoctorShortDto.builder()
                .doctorId(doctor.getEmployeeId())
                .person(personShortDto)
                .position(positionShortDto)
                .build();
        return DoctorWithTalonsShortDto.builder()
                .doctor(doctorShortDto)
                .talons(talons)
                .build();
    }

    public DoctorShortDto toDoctorShortDto(long doctorId, PersonShortDto person, PositionShortDto position) {
        return new DoctorShortDto(doctorId, person, position);
    }

    public DoctorIdentityDto toDoctorIdentityDto(Doctor doctor,
                                                 EmployeeStatus status,
                                                 String positionName) {
        return DoctorIdentityDto.builder()
                .employeeId(doctor.getEmployeeId())
                .userId(doctor.getUserId())
                .status(status)
                .positionName(positionName)
                .departmentId(doctor.getDepartment().getDepartmentId())
                .build();
    }
}
