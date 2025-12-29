package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetMedicalServicesDepByParamResp;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepDto;
import academy.kata.mis.medicalservice.mapper.MedicalServiceDepMapper;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import academy.kata.mis.medicalservice.repository.MedicalServiceDepRepository;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.MedicalServiceDepService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalServiceDepServiceImpl implements MedicalServiceDepService {
    private final DoctorService doctorService;
    private final MedicalServiceDepRepository medicalServiceDepRepository;
    private final MedicalServiceDepMapper medicalServiceDepMapper;

    @Override
    public GetMedicalServicesDepByParamResp getAllMedicalServiceByDepIdWithPagination(int page, int size,
                                                                                      Long doctorId, String serviceName,
                                                                                      String identifier,
                                                                                      List<DirectoryOrder> order,
                                                                                      UsableStatus usableStatus) {
        Long departmentId = doctorService.getDepartmentIdByDoctorId(doctorId);
        Sort sort = createSort(order);

        Pageable pageable = PageRequest.of(page - 1, size, sort);

        //Вынужденная мера, если оставлю null, то запрос к бд валится с ERROR: operator does not exist: text ~~ bytea
        //идет попытка сравнения бинарных данных (bytea) с varchar в репозитории, '' - обход проблемы и вроде
        //бы не криминал
        String normalizedIdentifier =
                (identifier == null || identifier.isBlank()) ? "" : identifier.toLowerCase();

        String normalizedServiceName =
                (serviceName == null || serviceName.isBlank()) ? "" : serviceName.toLowerCase();

        Page<MedicalServiceDep> medicalServiceDepPage = medicalServiceDepRepository
                .findAllMedServicesByDepartmentIdWithFilters(departmentId, normalizedServiceName, normalizedIdentifier,
                        usableStatus, pageable);

        List<MedicalServiceDepDto> medicalServiceDepDtoList = medicalServiceDepPage.stream()
                .map(medicalServiceDepMapper::getMedicalServiceDepDto)
                .toList();

        return new GetMedicalServicesDepByParamResp(medicalServiceDepPage.getTotalElements(), medicalServiceDepDtoList);
    }

    private Sort createSort(List<DirectoryOrder> order) {
        //дефолтная сортировка, если ничего не передали
        if (order == null || order.isEmpty()) {
            return Sort.by("medicalService.name").ascending();
        }
        List<Sort.Order> orders = new ArrayList<>(order.size());
        for (DirectoryOrder directoryOrder : order) {

            if (directoryOrder == null) {
                continue;
            }

            switch (directoryOrder) {
                case NAME_ASC -> orders.add(Sort.Order.asc("medicalService.name"));
                case NAME_DESC -> orders.add(Sort.Order.desc("medicalService.name"));
                case IDENTIFIER_ASC -> orders.add(Sort.Order.asc("medicalService.identifier"));
                case IDENTIFIER_DESC -> orders.add(Sort.Order.desc("medicalService.identifier"));
            }
        }
        return orders.isEmpty()
                ? Sort.by("medicalService.name").ascending()
                : Sort.by(orders);
    }
}