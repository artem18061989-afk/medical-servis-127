package academy.kata.mis.medicalservice.dto.entity.doctor;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import lombok.Builder;

@Builder
public record DoctorShortDto(long doctorId,
                             PersonShortDto person,
                             PositionShortDto position) {
}

