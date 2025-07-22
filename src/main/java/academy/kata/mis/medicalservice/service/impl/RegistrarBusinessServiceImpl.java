package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.service.RegistrarBusinessService;
import academy.kata.mis.medicalservice.service.RegistrarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.Principal;


@Service
@RequiredArgsConstructor
public class RegistrarBusinessServiceImpl implements RegistrarBusinessService {
    private final RegistrarService registrarService;




    @Override
    public GetCurrentRegistrarInfoResp getCurrentRegistrarInfoResp(Long registrarId, Principal principal) {

        PersonShortDto personShortDto =
                registrarService.getPersonShortDto(registrarId);
        GetPositionOrganizationDepartmentShortsDtos positionOrganizationDepartmenShortsDtos =
                registrarService.getPositionOrganizationDepartmentByEmployeeId(
                        registrarId);

        return new GetCurrentRegistrarInfoResp(
                registrarId,
                personShortDto,
                positionOrganizationDepartmenShortsDtos.position(),
                positionOrganizationDepartmenShortsDtos.medicalOrganization(),
                positionOrganizationDepartmenShortsDtos.department()
        );
    }
}
