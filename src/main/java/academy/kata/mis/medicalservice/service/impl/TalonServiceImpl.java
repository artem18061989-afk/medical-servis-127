package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class TalonServiceImpl implements TalonService {
    private final TalonRepository talonRepository;

    @Override
    public Set<Talon> findTalonsByDoctorIdAndDate(Long doctorId, LocalDate date) {
        return talonRepository.findAllByIdAndDate(doctorId, date);
    public TalonServiceImpl(TalonRepository talonRepository) {
        this.talonRepository = talonRepository;
    }


    public Talon getById(Long talonId) {
        return talonRepository.getById(talonId);
    }
}
