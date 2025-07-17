package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;

import java.util.UUID;

public interface RegistrarBuisinesService {
    GetCurrentUserRegistrarsResp getActiveRegistrars(UUID userId);
}
