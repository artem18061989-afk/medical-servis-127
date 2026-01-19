package academy.kata.mis.medicalservice.model.enums.ordering;

import lombok.Getter;
import org.springframework.data.domain.Sort;

@Getter
public enum DirectoryOrder {
    NAME_ASC(Sort.by("medicalService.name").ascending()),
    NAME_DESC(Sort.by("medicalService.name").descending()),
    IDENTIFIER_ASC(Sort.by("medicalService.identifier").ascending()),
    IDENTIFIER_DESC(Sort.by("medicalService.identifier").descending());

    private final Sort sort;

    DirectoryOrder(Sort sort) {
        this.sort = sort;
    }
}