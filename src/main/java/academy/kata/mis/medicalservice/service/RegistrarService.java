package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Registrar;

import java.util.Optional;

public interface RegistrarService {

    Optional<Registrar> getRegistrarByEmployeeIdWithMedAndDep(Long employeeId);
}
