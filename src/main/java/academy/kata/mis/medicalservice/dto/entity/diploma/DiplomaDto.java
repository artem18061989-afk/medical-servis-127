package academy.kata.mis.medicalservice.dto.entity.diploma;

import lombok.Builder;

@Builder
public record DiplomaDto(long id,
                         String name,
                         String number,
                         String university) {
}
