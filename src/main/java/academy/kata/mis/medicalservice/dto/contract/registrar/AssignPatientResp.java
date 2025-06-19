package academy.kata.mis.medicalservice.dto.contract.registrar;

import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithDoctorAndPatientDto;

public record AssignPatientResp(TalonWithDoctorAndPatientDto talon) {
}
