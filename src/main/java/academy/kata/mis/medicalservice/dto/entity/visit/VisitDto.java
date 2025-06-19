package academy.kata.mis.medicalservice.dto.entity.visit;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;

@Builder
public record VisitDto(long visitId,
                       LocalDateTime visitTime,
                       DoctorShortDto doctor,
                       List<MedicalServiceDepShortDto> medicalServices) {
}
