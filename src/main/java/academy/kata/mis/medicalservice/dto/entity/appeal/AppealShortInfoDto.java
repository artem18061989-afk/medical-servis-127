package academy.kata.mis.medicalservice.dto.entity.appeal;

import academy.kata.mis.medicalservice.dto.entity.visit.VisitWithServiсeDto;
import lombok.Builder;

import java.util.List;

@Builder
public record AppealShortInfoDto(Long employeeId,
                                 List<VisitWithServiсeDto> visitWithServise,
                                 Long orderId) {
}
