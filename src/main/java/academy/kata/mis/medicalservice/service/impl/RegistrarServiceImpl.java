package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.repository.RegistrarRepository;
import academy.kata.mis.medicalservice.service.RegistrarService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegistrarServiceImpl implements RegistrarService {
    private final RegistrarRepository registrarRepository;

    public List<Registrar> findRegistrarsByUserId(UUID userId) {
        return registrarRepository.findRegistrarsByUserId(userId);
    }
}
