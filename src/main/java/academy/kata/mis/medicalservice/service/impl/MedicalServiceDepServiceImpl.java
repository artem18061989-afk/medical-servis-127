package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.enums.ordering.DirectoryOrder;
import academy.kata.mis.medicalservice.repository.MedicalServiceDepRepository;
import academy.kata.mis.medicalservice.repository.specification.MedicalServiceDepSpecifications;
import academy.kata.mis.medicalservice.service.MedicalServiceDepService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MedicalServiceDepServiceImpl implements MedicalServiceDepService {
    private final MedicalServiceDepRepository medicalServiceDepRepository;

    @Override
    public Page<MedicalServiceDep> getAllMedicalServiceByDepIdWithPagination(int page, int size,
                                                                             Long departmentId, String serviceName,
                                                                             String identifier,
                                                                             List<DirectoryOrder> order,
                                                                             UsableStatus usableStatus) {

        Sort sort = createSort(order);
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        Specification<MedicalServiceDep> specification = MedicalServiceDepSpecifications.hasFilters(
                departmentId, serviceName, identifier, usableStatus);

        return medicalServiceDepRepository.findAll(specification, pageable);
    }

    private Sort createSort(List<DirectoryOrder> order) {
        //дефолтная сортировка, если ничего не передали или список пустой
        if (order == null || order.isEmpty()) {
            return Sort.by("medicalService.name").ascending();
        } else {
            return order.stream()
                    .map(DirectoryOrder::getSort)
                    .reduce(Sort::and)
                    .orElse(Sort.by("medicalService.name").ascending());
        }
    }
}