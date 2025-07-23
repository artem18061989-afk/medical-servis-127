package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.registrar.GetCurrentRegistrarInfoResp;

import java.security.Principal;


public interface RegistrarBusinessService {

    GetCurrentRegistrarInfoResp getCurrentRegistrarInfoResp(Long registrarId, Principal principal);

}