package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Registrar;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

public interface RegistrarService {
    List<Registrar> findRegistrarsByUserId(UUID userId);

    Optional<Registrar> getRegistrarByEmployeeIdWithMedAndDep(Long employeeId);
}
