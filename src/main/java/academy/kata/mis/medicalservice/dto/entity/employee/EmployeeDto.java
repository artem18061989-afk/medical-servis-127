package academy.kata.mis.medicalservice.dto.entity.employee;

import academy.kata.mis.medicalservice.dto.entity.diploma.DiplomaDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;

import java.util.List;

public record EmployeeDto(Long id,
                          PersonShortDto person,
                          PositionShortDto position,
                          List<DiplomaDto> diplomas) {
}
