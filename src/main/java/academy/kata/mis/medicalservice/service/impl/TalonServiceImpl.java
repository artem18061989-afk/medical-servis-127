package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class TalonServiceImpl implements TalonService {

    @Value("${patient.talon.visibility.days:14}")
    private int patientScopeDays;

    @Override
    public boolean isValidFreeTalon(Talon talon) {
        if (talon.getPatient() != null) return false;

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime scopeEnd = now.plusDays(patientScopeDays);
        LocalDateTime talonDateTime = talon.getDatetime();

        return !talonDateTime.isBefore(now) && !talonDateTime.isAfter(scopeEnd);
    }
}
