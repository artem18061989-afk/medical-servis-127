package academy.kata.mis.medicalservice.model.enums.ordering;

import org.springframework.data.domain.Sort;

public enum TalonOrder {
    DATETIME_ASC{
        @Override
        public Sort toSort() {
            return Sort.by("datetime").ascending();
        }
    },
    DATETIME_DESC{
        @Override
        public Sort toSort() {
            return Sort.by("datetime").descending();
        }
    };

    public abstract Sort toSort();
}
