package academy.kata.mis.medicalservice.dto.entity.doctor;

import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.diploma.DiplomaDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record DoctorInfoDto(long doctorId,
                            PersonShortDto person,
                            PositionShortDto position,
                            DepartmentShortDto department,
                            CabinetShortDto cabinet,
                            LocalDate startToWork,
                            LocalDate firedDate,
                            List<DiplomaDto> diplomas) {
}
