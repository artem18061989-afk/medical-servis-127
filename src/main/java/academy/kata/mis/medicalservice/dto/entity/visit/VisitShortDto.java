package academy.kata.mis.medicalservice.dto.entity.visit;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record VisitShortDto(long visitId,
                            LocalDateTime visitTime,
                            DoctorShortDto doctor) {
}
