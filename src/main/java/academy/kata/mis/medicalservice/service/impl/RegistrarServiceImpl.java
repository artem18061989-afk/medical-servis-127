package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.exception.RegistrarException;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class RegistrarServiceImpl implements RegistrarService {

    private final RegistrarRepository registrarRepository;

    @Override
    public Registrar getRegistrarByEmployeeIdWithMedAndDep(Long employeeId) {
        Registrar registrar = registrarRepository.findByEmployeeIdWithMedAndDep(employeeId);
        if (registrar == null) {
            throw new RegistrarException("Registrar with id=" + employeeId + " not found!");
        }
        return registrar;
    }
}
