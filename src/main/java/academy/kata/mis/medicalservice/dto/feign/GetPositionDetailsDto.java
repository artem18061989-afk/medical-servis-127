package academy.kata.mis.medicalservice.dto.feign;

import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.diploma.DiplomaDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.work.StartAndFiredDateDto;
import lombok.Builder;

import java.util.List;

@Builder
public record GetPositionDetailsDto(PositionShortDto position,
                                    DepartmentShortDto department,
                                    CabinetShortDto cabinet,
                                    StartAndFiredDateDto startAndFiredDate,
                                    List<DiplomaDto> diplomas) {
}
