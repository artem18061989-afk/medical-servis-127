package academy.kata.mis.medicalservice.dto.entity.doctor;

import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;

import java.time.LocalDate;

public record DoctorForDirectorDto(long doctorId,
                                   PersonShortDto person,
                                   PositionShortDto position,
                                   CabinetShortDto cabinet,
                                   LocalDate startToWork,
                                   LocalDate firedDate) {
}
