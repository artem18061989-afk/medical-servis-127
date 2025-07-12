package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.service.OrganizationBusinessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrganizationBusinessServiceImpl implements OrganizationBusinessService {

    private final StructureFeignClient structureFeignClient;

    @Override
    public OrganizationDto getOrganizationDtoByRegistrar(Registrar registrar) {
        return structureFeignClient.getOrganizationById(registrar
                .getMedicalOrganization()
                .getMedicalOrganizationId());
    }
}
