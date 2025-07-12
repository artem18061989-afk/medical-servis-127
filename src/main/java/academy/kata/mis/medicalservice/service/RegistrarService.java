package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Registrar;

public interface RegistrarService {

    Registrar getRegistrarByEmployeeIdWithMedAndDep(Long employeeId);
}
