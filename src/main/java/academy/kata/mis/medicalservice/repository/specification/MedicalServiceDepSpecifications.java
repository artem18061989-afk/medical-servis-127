package academy.kata.mis.medicalservice.repository.specification;

import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class MedicalServiceDepSpecifications {

    private MedicalServiceDepSpecifications() {
    }

    public static Specification<MedicalServiceDep> hasFilters(Long departmentId, String serviceName,
                                                              String identifier, UsableStatus usableStatus) {
        return ((root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(criteriaBuilder.equal(root.get("department").get("departmentId"), departmentId));

            if (serviceName != null) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("medicalService").get("name")),
                        "%" + serviceName.toLowerCase() + "%"));
            }

            if (identifier != null) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("medicalService").get("identifier")),
                        identifier.toLowerCase() + "%"));
            }

            predicates.add(criteriaBuilder.equal(root.get("medicalService").get("usableStatus"), usableStatus));
            predicates.add(criteriaBuilder.equal(root.get("usableStatus"), usableStatus));

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        });
    }
}