package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetTalonInfoResp;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonWithPatientDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.model.entity.Talon;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.model.exception.TalonOwnershipException;
import academy.kata.mis.medicalservice.repository.TalonRepository;
import academy.kata.mis.medicalservice.service.TalonService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TalonServiceImpl implements TalonService {
    private final TalonRepository talonRepository;
    private final PersonFeignClient personFeignClient;

    @Override
    public Set<Talon> findTalonsByDoctorIdAndDate(Long doctorId, LocalDate date) {
        return talonRepository.findAllByIdAndDate(doctorId, date);
    }

    @Override
    public Set<Talon> findFreeTalonsByDoctorIdAndDateRange(Long doctorId, LocalDateTime dateStart, LocalDateTime dateEnd) {
        return talonRepository.findFreeTalonsByDoctorIdAndDateRange(doctorId, dateStart, dateEnd);
    }

    @Override
    public Optional<Talon> findTalonById(Long talonId) {
        return talonRepository.findById(talonId);
    }

    @Override
    public GetTalonInfoResp getTalonFullInfo(Long talonId, UUID doctorUserId) {
        Talon talon = talonRepository.findById(talonId)
                .orElseThrow(() -> new NotFoundException("Talon with id: " + talonId + " does not exist"));

        if (!doctorUserId.equals(talon.getDoctor().getUserId())) {
            throw new TalonOwnershipException("Doctor is not the owner of the talon: " + talonId);
        }

        PersonShortDto personShortDto = personFeignClient.getPersonShortDto(talon.getPatient().getPersonId());
        PatientShortDto patientShortDto = new PatientShortDto(talon.getPatient().getPersonId(), personShortDto);

        return new GetTalonInfoResp(
                new TalonWithPatientDto(
                        talon.getId(),
                        talon.getDatetime(),
                        patientShortDto
                )
        );
    }


}
