package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.UpdateVisitReq;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.MedicalServiceDepRepository;
import academy.kata.mis.medicalservice.repository.VisitRepository;
import academy.kata.mis.medicalservice.service.VisitBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VisitBusinessServiceImpl implements VisitBusinessService {

    private final VisitRepository visitRepository;
    private final MedicalServiceDepRepository medicalServiceDepRepository;

    @Override
    public Visit updateVisit(UpdateVisitReq request, UUID currentUserId) {
        Visit visit = getVisitOrThrow(request.visitId());
        validateVisitAndDoctor(visit, currentUserId);

        List<MedicalServiceDep> services = getValidatedServices(request.medicalServicesDepIds(), visit.getDoctor());

        applyVisitChanges(visit, services, request.isClosed());

        return saveUpdatedVisit(visit);
    }

    private Visit getVisitOrThrow(Long visitId) {
        return visitRepository.findById(visitId)
                .orElseThrow(() -> new IllegalArgumentException("Visit not found"));
    }

    private void validateVisitAndDoctor(Visit visit, UUID currentUserId) {
        validateAppeal(visit.getAppeal());
        validateDoctor(visit.getDoctor(), currentUserId);
    }

    private List<MedicalServiceDep> getValidatedServices(List<Long> serviceIds, Doctor doctor) {
        List<MedicalServiceDep> services = medicalServiceDepRepository.findAllByIdWithDepartment(serviceIds);
        validateServices(services, doctor);
        return services;
    }

    private void applyVisitChanges(Visit visit, List<MedicalServiceDep> services, boolean closed) {
        visit.setMedicalServicesDep(services);
        visit.getAppeal().setStatus(closed ? AppealStatus.CLOSED : AppealStatus.OPEN);
    }

    private Visit saveUpdatedVisit(Visit visit) {
        return visitRepository.save(visit);
    }

    private void validateAppeal(Appeal appeal) {
        if (appeal == null || appeal.getStatus() == AppealStatus.BLOCKED) {
            log.error("Обращение недоступно или заблокировано: appeal={}", appeal);
            throw new IllegalStateException("Обращение недоступно или заблокировано");
        }
    }

    private void validateDoctor(Doctor doctor, UUID currentUserId) {
        if (doctor == null) {
            log.error("Доктор, связанный с визитом, не найден: currentUserId={}", currentUserId);
            throw new NotFoundException("Доктор, связанный с визитом, не найден");
        }
        if (!doctor.getUserId().equals(currentUserId)) {
            log.error("Авторизованный пользователь не является доктором этого визита: doctorUserId={}, currentUserId={}",
                    doctor.getUserId(), currentUserId);
            throw new AccessDeniedException("Авторизованный пользователь не является доктором этого визита");
        }
    }

    private void validateServices(List<MedicalServiceDep> services, Doctor doctor) {
        if (services.isEmpty()) {
            log.error("Некоторые услуги не найдены: doctorId={}", doctor.getEmployeeId());
            throw new IllegalArgumentException("Некоторые услуги не найдены");
        }
        for (MedicalServiceDep s : services) {
            if (!Objects.equals(s.getDepartment().getDepartmentId(), doctor.getDepartment().getDepartmentId())) {
                log.error("Услуга {} не принадлежит отделению доктора {}", s.getId(), doctor.getDepartment().getDepartmentId());
                throw new IllegalArgumentException("Услуга " + s.getId() + " не принадлежит отделению доктора");
            }
            if (s.getUsableStatus() != UsableStatus.ENABLE) {
                log.error("Услуга {} неактивна", s.getId());
                throw new IllegalArgumentException("Услуга " + s.getId() + " неактивна");
            }
        }
    }
    @Override
    public VisitDto toDto(Visit visit) {

        return VisitDto.builder()
                .visitId(visit.getId())
                .visitTime(visit.getVisitTime())
                .doctor(DoctorShortDto.builder()
                        .doctorId(visit.getDoctor().getEmployeeId())
                        .build())
                .medicalServices(
                        visit.getMedicalServicesDep().stream()
                                .map(ms -> MedicalServiceDepShortDto.builder()
                                        .name(ms.getMedicalService().getName())
                                        .build())
                                .toList()
                )
                .build();
    }
}