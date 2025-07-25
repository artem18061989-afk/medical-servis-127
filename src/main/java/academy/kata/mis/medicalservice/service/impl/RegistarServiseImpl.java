package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class RegistarServiseImpl implements RegistrarService {

    private final RegistrarRepository registrarRepository;

    @Override
    public List<Registrar> findRegistrarsByUserId(UUID userId) {
        return registrarRepository.findRegistrarsByUserId(userId);
    }

    @Override
    public Optional<Registrar> getRegistrarByEmployeeIdWithMedAndDep(Long employeeId) {
        return registrarRepository.findByEmployeeIdWithMedAndDep(employeeId);
    }

    @Override
    public Registrar findByEmployeeId(Long employeeId) {
        return registrarRepository.findByEmployeeId(employeeId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Registrar with employeeId=" + employeeId + " not found"));
    }

    @Override
    public boolean existsByEmployeeId(Long registrarId) {
        return registrarRepository.existsById(registrarId);
    }

}




