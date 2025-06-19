package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.building.BuildingShortDto;
import academy.kata.mis.medicalservice.dto.entity.cabinet.CabinetShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;

public record GetCurrentDoctorInfoResp(long doctorId,
                                       PersonShortDto person,
                                       PositionShortDto position,
                                       OrganizationDto medicalOrganization,
                                       BuildingShortDto building,
                                       CabinetShortDto cabinet) {
}
