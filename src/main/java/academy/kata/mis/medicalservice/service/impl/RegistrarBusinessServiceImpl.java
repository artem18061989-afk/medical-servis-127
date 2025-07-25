package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithRegistrarsShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.entity.registrar.RegistrarShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.mapper.DoctorMapper;
import academy.kata.mis.medicalservice.mapper.RegistrarMapper;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarBusinessService;
import academy.kata.mis.medicalservice.service.RegistrarService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegistrarBusinessServiceImpl implements RegistrarBusinessService {
    private final RegistrarService registrarService;
    private final RegistrarRepository registrarRepository;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final DoctorMapper doctorMapper;
    private final RegistrarMapper registrarMapper;


    @Override
    public GetCurrentUserRegistrarsResp getActiveRegistrars(UUID userId) {
        List<Registrar> registrars = registrarService.findRegistrarsByUserId(userId);
        if (registrars.isEmpty()) {
            return emptyAnswer();
        }

        // Собираем employeeId регистраторов
        Set<Long> employeeIds = registrars.stream()
                .map(Registrar::getEmployeeId)
                .collect(Collectors.toSet());

        // Фильтруем по статусу WORK
        List<GetEmployeeStatusDto> statuses = structureFeignClient.getEmployeeStatusByEmployeeIds(employeeIds);
        Set<Long> workingIds = statuses.stream()
                .filter(dto -> EmployeeStatus.WORK.name().equalsIgnoreCase(dto.status()))
                .map(GetEmployeeStatusDto::employeeId)
                .collect(Collectors.toSet());

        List<Registrar> activeRegistrars = registrars.stream()
                .filter(r -> workingIds.contains(r.getEmployeeId()))
                .toList();

        if (activeRegistrars.isEmpty()) {
            return emptyAnswer();
        }

        // Получаем организации
        Set<Long> orgIds = activeRegistrars.stream()
                .map(r -> r.getMedicalOrganization().getMedicalOrganizationId())
                .collect(Collectors.toSet());

        Map<Long, OrganizationDto> orgMap = orgIds.stream()
                .collect(Collectors.toMap(
                        id -> id,
                        structureFeignClient::getOrganizationById
                ));

        // Группируем регистраторов по организациям
        Map<Long, List<RegistrarShortDto>> grouped = new HashMap<>();
        for (Registrar r : activeRegistrars) {
            long orgId = r.getMedicalOrganization().getMedicalOrganizationId();
            PersonShortDto person = personFeignClient.getPersonShortDto(r.getPersonId());

            RegistrarShortDto registrarShort = registrarMapper.toRegistrarShortDto(r, person);
            grouped.computeIfAbsent(orgId, k -> new ArrayList<>()).add(registrarShort);
        }

        // Собираем финальный список DTO
        List<OrganizationWithRegistrarsShortDto> result = grouped.entrySet().stream()
                .map(entry -> {
                    OrganizationDto org = orgMap.get(entry.getKey());
                    OrganizationShortDto orgShort = doctorMapper.createOrganizationShortDto(org.id(), org.name());
                    return new OrganizationWithRegistrarsShortDto(orgShort, entry.getValue());
                })
                .toList();

        return new GetCurrentUserRegistrarsResp(result);
    }

    private GetCurrentUserRegistrarsResp emptyAnswer() {
        return new GetCurrentUserRegistrarsResp(Collections.emptyList());
    }

    @Override
    public GetCurrentRegistrarInfoResp getCurrentRegistrarInfoResp(Long registrarId) {
        Long personId = registrarRepository.getPersonId(registrarId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find personId by registrarId =" + registrarId));
        PersonShortDto personShortDto =
                personFeignClient.getPersonShortDto(personId);
        GetPositionOrganizationDepartmentShortsDtos positionOrganizationDepartmenShortsDtos =
                structureFeignClient.getPositionOrganizationDepartmentByEmployeeId(
                        registrarId);

        return new GetCurrentRegistrarInfoResp(
                registrarId,
                personShortDto,
                positionOrganizationDepartmenShortsDtos.position(),
                positionOrganizationDepartmenShortsDtos.medicalOrganization(),
                positionOrganizationDepartmenShortsDtos.department()
        );
    }

    @Override
    public PersonShortDto getPersonShortDto(Long registrarId) {
        Long personId = registrarRepository.getPersonId(registrarId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Can't find personId by registrarId =" + registrarId));
        return personFeignClient.getPersonShortDto(personId);
    }

    @Override
    public List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(Long employeeId) {
        return structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(employeeId));
    }

    @Override
    public GetPositionOrganizationDepartmentShortsDtos getPositionOrganizationDepartmentByEmployeeId(Long registrarId) {
        return structureFeignClient.getPositionOrganizationDepartmentByEmployeeId(registrarId);
    }

}