package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationWithRegistrarsShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.registrar.RegistrarShortDto;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RegistrarMapper {

    public RegistrarShortDto toRegistrarShortDto(Registrar registrar, PersonShortDto person) {
        return new RegistrarShortDto(registrar.getEmployeeId(), person);
    }

    public OrganizationWithRegistrarsShortDto createOrganizationWithRegistrarsShortDto(
            OrganizationShortDto organizationShortDto, List<RegistrarShortDto> registrars) {
        return new OrganizationWithRegistrarsShortDto(organizationShortDto, registrars);
    }

    public GetCurrentUserRegistrarsResp createGetCurrentUserRegistrarsResp(List<OrganizationWithRegistrarsShortDto> organizationWithRegistrars) {
        return new GetCurrentUserRegistrarsResp(organizationWithRegistrars);
    }
}
