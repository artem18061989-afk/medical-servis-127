package academy.kata.mis.medicalservice.dto.entity.doctor;

import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import lombok.Builder;

@Builder
public record DoctorDto(long doctorId,
                        PersonShortDto person,
                        PositionShortDto position,
                        CabinetShortDto cabinet) {
}
