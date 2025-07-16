package academy.kata.mis.medicalservice.model.enums.ordering;

import org.springframework.data.domain.Sort;

public enum DiseaseOrder {
    NAME_ASC("disease.name", Sort.Direction.ASC),
    NAME_DESC("disease.name", Sort.Direction.DESC),
    IDENTIFIER_ASC("disease.identifier", Sort.Direction.ASC),
    IDENTIFIER_DESC("disease.identifier", Sort.Direction.DESC),;

    private final String field;
    private final Sort.Direction direction;

    DiseaseOrder(String field, Sort.Direction direction) {
        this.field = field;
        this.direction = direction;
    }

     public Sort.Order toSortOrder() {
        return new Sort.Order(direction, field);
     }
}
