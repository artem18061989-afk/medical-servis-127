package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithDoctorDto;

import java.util.List;

public record GetAssignedTalonsByPatientResp(List<TalonWithDoctorDto> talons) {
}
