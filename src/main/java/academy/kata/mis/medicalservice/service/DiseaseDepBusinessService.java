package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDiseaseDepByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import org.springframework.data.domain.Sort;

public interface DiseaseDepBusinessService {
    GetDiseaseDepByParamResp getDiseaseDepByParam(int page,
                                                  int size,
                                                  long doctorId,
                                                  String diseaseName,
                                                  String identifier,
                                                  Sort sort,
                                                  UsableStatus usableStatus);
}
