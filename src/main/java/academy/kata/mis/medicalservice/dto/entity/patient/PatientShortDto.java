package academy.kata.mis.medicalservice.dto.entity.patient;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import lombok.Builder;

@Builder
public record PatientShortDto(long patientId,
                              PersonShortDto person) {
}
