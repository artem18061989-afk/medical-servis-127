package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.mapper.PatientMapper;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.service.TalonBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
@Slf4j
@Service
@RequiredArgsConstructor
public class TalonBusinessServiceImpl implements TalonBusinessService {
    private final PersonFeignClient personFeignClient;
    private final PatientMapper patientMapper;
    @Override
    public GetTalonInfoResp getTalonFullInfo(Talon talon) {
        PatientShortDto patientShortDto = null;
        if (talon.getPatient() != null) {
            PersonShortDto personShortDto =
                    personFeignClient.getPersonShortDto(talon.getPatient().getPersonId());
            patientShortDto = patientMapper.toPatientShortDto(talon.getPatient(), personShortDto);
        }
        TalonWithPatientDto talonWithPatientDto =
                new TalonWithPatientDto(talon.getId(), talon.getDatetime(), patientShortDto);
        return new GetTalonInfoResp(talonWithPatientDto);
    }
}

