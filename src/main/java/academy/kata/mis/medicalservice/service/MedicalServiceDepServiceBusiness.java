package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetMedicalServicesDepByParamResp;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;

import java.util.List;

public interface MedicalServiceDepServiceBusiness {
    GetMedicalServicesDepByParamResp getAllMedServiceByDepIdWithPagination(int page, int size,
                                                                           Long doctorId, String serviceName,
                                                                           String identifier,
                                                                           List<DirectoryOrder> order,
                                                                           UsableStatus status);
}
