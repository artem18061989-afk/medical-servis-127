package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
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
    public Talon findById(Long talonId) {
        return talonRepository.findById(talonId)
                .orElseThrow(() -> new NotFoundException("Talon with id: " + talonId + " does not exist"));
    }
}
