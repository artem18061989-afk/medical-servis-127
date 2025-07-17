package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Registrar;

import java.util.List;
import java.util.UUID;

public interface RegistrarService {
    List<Registrar> findRegistrarsByUserId(UUID userId);
}
