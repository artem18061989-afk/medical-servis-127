package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TalonService {
    Set<Talon> findTalonsByDoctorIdAndDate(Long doctorId, LocalDate now);

    Set<Talon> findFreeTalonsByDoctorIdAndDateRange(Long doctorId, LocalDateTime dateStart, LocalDateTime dateEnd);

    Optional<Talon> findTalonById(Long id);

    boolean existsActiveTalonInDepartment(Long patientId, Long departmentId);

    void saveTalon(Talon talon);

    Optional<Talon> findTalonWithDoctorAndDepartmentById(Long id);

    List<Talon> findTalonsByDoctorWithDateAndSort(Long doctorId, LocalDateTime start, LocalDateTime end, TalonOrder talonOrder);

}
