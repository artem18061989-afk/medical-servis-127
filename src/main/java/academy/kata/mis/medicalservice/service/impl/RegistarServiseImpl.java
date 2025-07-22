package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class RegistarServiseImpl implements RegistrarService {
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final RegistrarRepository registrarRepository;


    @Override
    public Registrar findByEmployeeId(Long employeeId) {

        return registrarRepository.findByEmployeeId(employeeId).orElseThrow();
    }

    @Override
    public PersonShortDto getPersonShortDto(Long registrarId) {
        Long personId = registrarRepository.getPersonId(registrarId).orElseThrow();

        return personFeignClient.getPersonShortDto(personId);
    }

    @Override
    public long getMedicalOrganizationId(Long employeeId) {
        return registrarRepository.getMedicalOrganizationId(employeeId).orElseThrow();
    }

    @Override
    public List<GetEmployeeStatusDto> getEmployeeStatusByEmployeeIds(Long employeeId) {
        return structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(employeeId));

    }

    @Override
    public GetPositionOrganizationDepartmentShortsDtos getPositionOrganizationDepartmentByEmployeeId(Long registrarId) {
        return structureFeignClient.getPositionOrganizationDepartmentByEmployeeId(registrarId);
    }

    @Override
    public boolean existsByEmployeeId(Long registrarId) {
        return registrarRepository.existsById(registrarId);

    }

    @Override
    public Optional<Registrar> getRegistrarByEmployeeIdWithMedAndDep(Long employeeId) {
        return Optional.empty();
    }
}




