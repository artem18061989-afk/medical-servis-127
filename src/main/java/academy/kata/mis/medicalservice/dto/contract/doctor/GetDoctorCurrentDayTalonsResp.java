package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.day.DayWithDoctorsDto;
import lombok.Builder;

@Builder
public record GetDoctorCurrentDayTalonsResp(DayWithDoctorsDto day) {
}
