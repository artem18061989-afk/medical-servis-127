package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.entity.appeal.AppealShortInfoDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitWithServiсeDto;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.exception.AppealNotFoundException;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.service.AppealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
@Slf4j

@Service
@RequiredArgsConstructor
public class AppealServiceImpl implements AppealService {
    private final AppealRepository appealRepository;

    @Override
    public Appeal findAppealByPatientAndAppeal(Long appealId, Long patientId) {
        return appealRepository.findAppealByPatientAndAppeal(appealId, patientId)
                .orElseThrow(() -> {
                    log.warn("Appeal with ID {} not found for current patient", appealId);
                    return new AppealNotFoundException("Обращение не найдено :(");
                });
    }

    @Override
    public Appeal getAppealById(Long appeal_id) {
        return appealRepository.getAppealWithDiseaseDepAndDiseasesAndVisitsByAppealId(appeal_id);
    }

    @Override
    public Page<Appeal> findByPatientPersonIdAndStatus(Long patientId, AppealStatus status, Pageable pageable) {
        return appealRepository.findByPatientPersonIdAndStatus(patientId, status, pageable);
    }

    @Override
    public Set<Appeal> getAllAppealsByIds(Set<Long> appealIDs) {
        return new HashSet<>(appealRepository.findAllById(appealIDs));
    }

    @Override
    public Set<LocalDateTime> findVisitTimesByAppealId(Long appealId) {
        return appealRepository.findVisitTimesByAppealId(appealId);
    }

    @Override
    public List<Long> findAppealIdsNotBelongingToOrganization(Set<Long> appealIds, Long organizationId) {
        return appealRepository.findAppealIdsNotBelongingToOrganization(appealIds, organizationId);
    }

    @Override
    public Appeal getAppealByIdWithFullVisitDetails(Long appealId) {
        return appealRepository.findByIdWithFullVisitDetails(appealId)
                .orElseThrow(() -> new AppealNotFoundException("Appeal not found with id: " + appealId));
    }

    @Override
    public List<AppealShortInfoDto> getAppealShortInfo(Set<Long> visitIds) {
        List<Appeal> appeals = appealRepository.findAppealsWithFullDetailsByVisitIds(visitIds);
        return appeals.stream()
                .flatMap(appeal -> appeal.getVisits().stream()
                        .map(visit -> createAppealShortInfoDto(appeal, visit)))
                .collect(Collectors.toList());
    }

    private AppealShortInfoDto createAppealShortInfoDto(Appeal appeal, Visit visit) {
        return new AppealShortInfoDto(
                visit.getDoctor().getEmployeeId(),
                List.of(createVisitWithServiceDto(visit)),
                appeal.getOrderId()
        );
    }

    private VisitWithServiсeDto createVisitWithServiceDto(Visit visit) {
        List<MedicalServiceShortDto> services = visit.getMedicalServicesDep().stream()
                .map(this::createMedicalServiceShortDto)
                .collect(Collectors.toList());
        return new VisitWithServiсeDto(visit.getId(), services);
    }

    private MedicalServiceShortDto createMedicalServiceShortDto(MedicalServiceDep msd) {
        MedicalService ms = msd.getMedicalService();
        return new MedicalServiceShortDto(
                ms.getMedicalServiceId(),
                ms.getName(),
                ms.getIdentifier()
        );
    }
}