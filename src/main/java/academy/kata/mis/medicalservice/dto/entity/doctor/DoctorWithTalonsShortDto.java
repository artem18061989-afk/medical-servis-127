package academy.kata.mis.medicalservice.dto.entity.doctor;

import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;
import lombok.Builder;

import java.util.List;

@Builder
public record DoctorWithTalonsShortDto(DoctorShortDto doctor,
                                       List<TalonShortDto> talons) {
}
