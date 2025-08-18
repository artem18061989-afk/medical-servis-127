package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.model.entity.Talon;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface TalonService {
    Set<Talon> findTalonsByDoctorIdAndDate(Long doctorId, LocalDate now);

    Set<Talon> findFreeTalonsByDoctorIdAndDateRange(Long doctorId, LocalDateTime dateStart, LocalDateTime dateEnd);

    Optional<Talon> findTalonById(Long talonId);

    GetTalonInfoResp getTalonFullInfo(Long talonId, UUID doctorUserId);
}
