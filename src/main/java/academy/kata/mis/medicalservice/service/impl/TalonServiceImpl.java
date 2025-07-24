package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.repository.TalonRepository;

public class TalonServiceImpl {
    private final TalonRepository talonRepository;

    public TalonServiceImpl(TalonRepository talonRepository) {
        this.talonRepository = talonRepository;
    }


    public Talon getById(Long talonId) {
        return talonRepository.getById(talonId);
    }
}
