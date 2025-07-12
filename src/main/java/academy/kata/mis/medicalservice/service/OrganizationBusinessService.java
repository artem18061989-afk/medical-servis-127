package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.model.entity.Registrar;

public interface OrganizationBusinessService {

    OrganizationDto getOrganizationDtoByRegistrar(Registrar registrar);
}
