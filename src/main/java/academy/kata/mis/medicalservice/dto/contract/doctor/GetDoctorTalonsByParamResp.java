package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.day.DayWithDoctorsDto;
import lombok.Builder;

import java.util.List;
@Builder
public record GetDoctorTalonsByParamResp(long count, List<DayWithDoctorsDto> days) {
}
