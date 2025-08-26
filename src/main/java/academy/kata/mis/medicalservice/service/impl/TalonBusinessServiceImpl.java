package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.mapper.PatientMapper;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.model.exception.TalonOwnershipException;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.service.TalonBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;
@Slf4j
@Service
@RequiredArgsConstructor
public class TalonBusinessServiceImpl implements TalonBusinessService {
    private final TalonRepository talonRepository;
    private final PersonFeignClient personFeignClient;
    private final PatientMapper patientMapper;

    @Override
    public GetTalonInfoResp getTalonFullInfo(Long talonId, UUID doctorUserId) {
        Talon talon = talonRepository.findById(talonId)
                .orElseThrow(() -> new NotFoundException("Talon with id: " + talonId + " does not exist"));

        if (!doctorUserId.equals(talon.getDoctor().getUserId())) {
            log.debug("doctor with id {} have wrong authentification", doctorUserId);
            throw new TalonOwnershipException("Doctor is not the owner of the talon: " + talonId);
        }

        PersonShortDto personShortDto =
                personFeignClient.getPersonShortDto(talon.getPatient().getPersonId());

        PatientShortDto patientShortDto =
                patientMapper.toPatientShortDto(talon.getPatient(), personShortDto);

        TalonWithPatientDto talonWithPatientDto =
                new TalonWithPatientDto(talon.getId(), talon.getDatetime(), patientShortDto);

        return new GetTalonInfoResp(talonWithPatientDto);
    }
}
