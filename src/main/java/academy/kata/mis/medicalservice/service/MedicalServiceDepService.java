package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import org.springframework.data.domain.Page;

import java.util.List;

public interface MedicalServiceDepService {
    Page<MedicalServiceDep> getAllMedicalServiceByDepIdWithPagination(int page, int size, Long departmentId,
                                                                      String serviceName, String identifier,
                                                                      List<DirectoryOrder> order,
                                                                      UsableStatus usableStatus);
}