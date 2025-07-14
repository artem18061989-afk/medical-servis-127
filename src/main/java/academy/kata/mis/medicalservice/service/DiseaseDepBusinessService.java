package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDiseaseDepByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DiseaseOrder;

import java.util.List;

public interface DiseaseDepBusinessService {
    GetDiseaseDepByParamResp getDiseaseDepByParam(int page,
                                                  int size,
                                                  long doctorId,
                                                  String diseaseName,
                                                  String identifier,
                                                  List<DiseaseOrder> order,
                                                  UsableStatus usableStatus);
}
