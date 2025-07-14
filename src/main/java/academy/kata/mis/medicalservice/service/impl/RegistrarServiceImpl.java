package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.exception.RegistrarAccessException;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class RegistrarServiceImpl implements RegistrarService {

    private final RegistrarRepository registrarRepository;

    @Override
    public Registrar getRegistrarByEmployeeIdWithMedAndDep(Long employeeId) {
        return registrarRepository.findByEmployeeIdWithMedAndDep(employeeId)
                .orElseThrow(() -> {
                    log.error("Registrar with id={} not found!", employeeId);
                    return new RegistrarAccessException("Registrar not found!");
                });
    }
}
