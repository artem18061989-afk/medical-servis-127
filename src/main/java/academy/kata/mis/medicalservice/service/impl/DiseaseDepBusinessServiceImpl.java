package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDiseaseDepByParamResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.service.DiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import academy.kata.mis.medicalservice.service.DoctorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiseaseDepBusinessServiceImpl implements DiseaseDepBusinessService {

    private final DiseaseDepService diseaseDepService;
    private final DoctorService doctorService;

    @Override
    public GetDiseaseDepByParamResp getDiseaseDepByParam(int page,
                                                         int size,
                                                         long doctorId,
                                                         String diseaseName,
                                                         String identifier,
                                                         Sort sort,
                                                         UsableStatus usableStatus) {
        Long departmentId = doctorService.getDepartmentIdByDoctorId(doctorId);
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Page<DiseaseDepDto> diseasePage = diseaseDepService
                .getDiseaseByDep(departmentId, diseaseName, identifier, usableStatus, pageable);
        return new GetDiseaseDepByParamResp(diseasePage.getTotalElements(), diseasePage.getContent());
    }

}
