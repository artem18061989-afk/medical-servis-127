package academy.kata.mis.medicalservice.dto.contract.patient;

import academy.kata.mis.medicalservice.dto.entity.day.DateWithTalons;

import java.util.List;

public record GetDoctorTalonsResp(long count, List<DateWithTalons> dates) {
}
