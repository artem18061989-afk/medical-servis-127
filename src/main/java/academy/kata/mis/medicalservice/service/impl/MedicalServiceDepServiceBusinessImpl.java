package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetMedicalServicesDepByParamResp;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepDto;
import academy.kata.mis.medicalservice.mapper.MedicalServiceDepMapper;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.MedicalServiceDepService;
import academy.kata.mis.medicalservice.service.MedicalServiceDepServiceBusiness;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalServiceDepServiceBusinessImpl implements MedicalServiceDepServiceBusiness {
    private final MedicalServiceDepService medicalServiceDepService;
    private final DoctorService doctorService;
    private final MedicalServiceDepMapper medicalServiceDepMapper;


    @Override
    public GetMedicalServicesDepByParamResp getAllMedServiceByDepIdWithPagination(int page, int size,
                                                                                  Long doctorId, String serviceName,
                                                                                  String identifier,
                                                                                  List<DirectoryOrder> order,
                                                                                  UsableStatus status) {
        Long departmentId = doctorService.getDepartmentIdByDoctorId(doctorId);
        Page<MedicalServiceDep> medServiceDepPage = medicalServiceDepService
                .getAllMedicalServiceByDepIdWithPagination(page, size, departmentId, serviceName, identifier, order, status);

        List<MedicalServiceDepDto> medicalServiceDepDtos = medServiceDepPage.stream()
                .map(medicalServiceDepMapper::getMedicalServiceDepDto)
                .toList();
        return new GetMedicalServicesDepByParamResp(medServiceDepPage.getTotalElements(), medicalServiceDepDtos);
    }
}