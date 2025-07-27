package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Talon;

import java.time.LocalDate;
import java.util.Set;

public interface TalonService {
    Set<Talon> findTalonsByDoctorIdAndDate(Long doctorId, LocalDate now);

    Talon getById(Long talonId);
}
