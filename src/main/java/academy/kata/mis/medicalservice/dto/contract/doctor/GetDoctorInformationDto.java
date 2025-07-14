package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.building.BuildingShortDto;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import lombok.Builder;

@Builder
public record GetDoctorInformationDto(PositionShortDto positionShortDto,
                                   OrganizationDto organizationDto,
                                   CabinetShortDto cabinetShortDto,
                                   BuildingShortDto buildingShortDto) {

}
