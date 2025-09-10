package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.enums.ordering.TalonOrder;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class TalonServiceImpl implements TalonService {
    private final TalonRepository talonRepository;

    @Override
    public Set<Talon> findTalonsByDoctorIdAndDate(Long doctorId, LocalDate date) {
        return talonRepository.findAllByIdAndDate(doctorId, date);
    }

    @Override
    public Set<Talon> findFreeTalonsByDoctorIdAndDateRange(Long doctorId, LocalDateTime dateStart, LocalDateTime dateEnd) {
        return talonRepository.findFreeTalonsByDoctorIdAndDateRange(doctorId, dateStart, dateEnd);
    }

    @Override
    public Optional<Talon> findTalonById(Long id) {
        return talonRepository.findById(id);
    }

    @Override
    public boolean existsActiveTalonInDepartment(Long patientId, Long departmentId) {
        return talonRepository.existsActiveTalonInDepartment(patientId, departmentId);
    }

    @Override
    public void saveTalon(Talon talon) {
        talonRepository.save(talon);
    }

    @Override
    public Optional<Talon> findTalonWithDoctorAndDepartmentById(Long id) {
        return talonRepository.findTalonWithDoctorAndDepartmentById(id);
    }

    @Override
    public List<Talon> findTalonsByDoctorWithDateAndSort(Long doctorId, LocalDateTime start, LocalDateTime end, TalonOrder talonOrder) {
        if (talonOrder == TalonOrder.DATETIME_ASC) {
            return talonRepository.findTalonsByDoctorWithDateAndSort(doctorId, start, end,talonOrder.toSort());
        }
        return talonRepository.findTalonsByDoctorWithDateAndSortDESC(doctorId, start, end, talonOrder.toSort());
    }

}
