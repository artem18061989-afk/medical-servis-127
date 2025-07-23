package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentUserRegistrarsResp;
import java.util.UUID;
import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;

import java.security.Principal;


public interface RegistrarBusinessService {
    GetCurrentUserRegistrarsResp getActiveRegistrars(UUID userId);
    GetCurrentRegistrarInfoResp getCurrentRegistrarInfoResp(Long registrarId, Principal principal);
}