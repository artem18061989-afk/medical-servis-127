package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class RegistrarServiceImpl implements RegistrarService {

    private final RegistrarRepository registrarRepository;

    public List<Registrar> findRegistrarsByUserId(UUID userId) {
        return registrarRepository.findRegistrarsByUserId(userId);
        }

    @Override
    public Optional<Registrar> getRegistrarByEmployeeIdWithMedAndDep(Long employeeId) {
        return registrarRepository.findByEmployeeIdWithMedAndDep(employeeId);
    }
}
