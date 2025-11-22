package academy.kata.mis.medicalservice.dto.entity.visit;

import lombok.Builder;
import java.util.List;

@Builder
public record UpdateVisitReq(
        long visitId,
        List<Long> medicalServicesDepIds,
        boolean isClosed
) {}