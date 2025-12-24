package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetAppealInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealFullInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.contract.service.MedicalServiceOrgRequest;
import academy.kata.mis.medicalservice.dto.entity.appeal.AppealFullInfoDto;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonWithStructureDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.entity.price.PriceByServiceAndOrgShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitPriceDateDto;
import academy.kata.mis.medicalservice.dto.kafka.GenerateDocument;
import academy.kata.mis.medicalservice.feign.EconomicFeignClient;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.kafka.service.KafkaReportService;
import academy.kata.mis.medicalservice.mapper.*;
import academy.kata.mis.medicalservice.model.entity.*;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.service.AppealBusinessService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppealBusinessServiceImpl implements AppealBusinessService {
    private final DoctorAppealMapper doctorAppealMapper;
    private final DiseaseDepMapper diseaseDepMapper;
    private final PatientMapper patientMapper;
    private final DoctorMapper doctorMapper;
    private final VisitMapper visitMapper;
    private final EconomicFeignClient economicFeignClient;
    private final StructureFeignClient structureFeignClient;
    private final PersonFeignClient personFeignClient;
    private final ObjectMapper objectMapper;
    private final KafkaReportService kafkaReportService;

    @Override
    public GetAppealFullInfoForPatientResp getAppealFullInfoForPatient(Appeal appeal) {

        List<Long> visitIds = new ArrayList<>();
        List<Long> visitServices = new ArrayList<>();
        List<Long> visitOrgs = new ArrayList<>();
        List<LocalDate> visitDates = new ArrayList<>();


        Set<Long> ids = new HashSet<>();
        ids.add(appeal.getPatient().getPersonId());
        appeal.getVisits().forEach(visit -> {
            ids.add(visit.getDoctor().getPersonId());
            visit.getMedicalServicesDep().forEach(msd -> {

                visitIds.add(visit.getId());
                visitServices.add(msd.getMedicalService().getMedicalServiceId());
                visitOrgs.add(msd.getDepartment().getMedicalOrganization().getMedicalOrganizationId());
                visitDates.add(LocalDate.from(visit.getVisitTime()));

            });
        });



        List<PersonShortDto> people = personFeignClient.getPersonShortDtos(ids);
        List<VisitPriceDateDto> visitsPrices = economicFeignClient.getPricesForVisits(visitIds,
                visitServices, visitOrgs, visitDates);

        List<PersonWithStructureDto> employees = structureFeignClient.getPositionsShortDto(ids.stream().toList());

        //надо еще запросить деняшки в экономик сервисе и позиции в структурном сервисе



        return patientMapper.getAppealFullInfoForPatientResp(people, employees, visitsPrices, appeal);
    }



    @Override
    public GetAppealInfoResp getAppealInfo(Doctor doctor, Patient patient, Appeal appeal, List<PersonShortDto> personShorts, GetEmployeeStatusAndPositionShortDtoResp statusAndPosition) {
        log.debug("[getGetAppealInfoResp request]");
        return doctorAppealMapper.getGetAppealInfoResp(
                doctor, patient.getPersonId(), appeal, personShorts, statusAndPosition);
    }

    @Override
    public GetAppealFullInfoResp getAppealFullInfo(Doctor doctor, Patient patient, Appeal appeal, boolean generatePdf) {

        Long orgId = doctor.getDepartment()
                .getMedicalOrganization().getMedicalOrganizationId();

        GetEmployeeStatusAndPositionShortDtoResp employeeStatusAndPositionShortDto =
                structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(doctor.getEmployeeId());
        if (employeeStatusAndPositionShortDto.status().equals(EmployeeStatus.FIRED)) {
            log.debug("[getAppealFullInfo]doctor with id {} is FIRED", doctor.getEmployeeId());
            throw new BusinessValidationException("doctor is FIRED");
        }
        PositionShortDto positionShortDto = employeeStatusAndPositionShortDto.positionShortDto();

        PersonShortDto doctorPersonShortDto = personFeignClient.getPersonShortDto(doctor.getPersonId());
        PersonShortDto patientPersonShortDto = personFeignClient.getPersonShortDto(patient.getPersonId());

        List<PriceByServiceAndOrgShortDto> prices = economicFeignClient
                .getPricesByServiceAndOrg(getRequests(appeal.getVisits(),
                        orgId, appeal.getCreateDate(), appeal.getCloseDate()));

        DoctorShortDto doctorShortDto = doctorMapper.toDoctorShortDto(doctor.getEmployeeId(), doctorPersonShortDto, positionShortDto);
        DiseaseDepShortDto diseaseDepShortDto = diseaseDepMapper.getDiseaseDepShortDto(appeal.getDiseaseDep());
        PatientShortDto patientShortDto = patientMapper.toPatientShortDto(patient, patientPersonShortDto);

        List<VisitFullDto> visits = visitMapper.getVisitsFullDto(appeal.getVisits(), doctorShortDto, prices, orgId);

        GetAppealFullInfoResp response = new GetAppealFullInfoResp(appeal.getId(), appeal.getStatus(),
                patientShortDto, diseaseDepShortDto, visits);
        if (generatePdf) {
            GenerateDocument generateDocument = getGenerateDocument(doctor.getUserId(),
                    doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId(), response);
            kafkaReportService.appealReportGeneration(generateDocument);
        }

        log.debug("[getAppealFullInfo] response: {}", response);
        return response;
    }

    private MedicalServiceOrgRequest getRequests(Set<Visit> visits, Long orgId, LocalDate createDate, LocalDate closeDate) {
        Set<Long> medicalServiceIds = new HashSet<>();
        if (visits == null || visits.isEmpty()) {
            log.debug("[getRequests] Visits must not be null or empty");
            throw new BusinessValidationException("Visits must not be null or empty");
        }
        for (Visit visit : visits) {
            if (visit == null) {
                log.debug("[getRequests] Null visit found in visits set");
                throw new BusinessValidationException("Visit must not be null");
            }
            List<MedicalServiceDep> deps = visit.getMedicalServicesDep();
            if (deps == null) {
                log.debug("[getRequests] Medical services list is null in visit (id={})", visit.getId());
                throw new BusinessValidationException("Medical services in visit must not be null");
            }
            for (MedicalServiceDep dep : deps) {
                if (dep == null) {
                    log.debug("[getRequests] Null MedicalServiceDep found in visit (id={})", visit.getId());
                    throw new BusinessValidationException("MedicalServiceDep must not be null");
                }
                Long serviceId = dep.getMedicalService().getMedicalServiceId();
                medicalServiceIds.add(serviceId);
            }
        }

        return MedicalServiceOrgRequest.builder()
                .orgId(orgId)
                .medicalServiceIds(medicalServiceIds)
                .createAppeal(createDate)
                .closeAppeal(closeDate != null
                        ? closeDate
                        : LocalDate.now())
                .build();
    }

    private GenerateDocument getGenerateDocument(UUID uuid, Long orgId, GetAppealFullInfoResp response) {

        AppealFullInfoDto appealFullInfoDto = new AppealFullInfoDto(
                response.appealId(),
                response.appealStatus(),
                response.patient(),
                response.disease(),
                response.visits()
        );

        JsonNode payload = objectMapper.valueToTree(appealFullInfoDto);

        return GenerateDocument.builder()
                .ownerUserId(uuid)
                .organizationId(orgId)
                .payload(payload)
                .requestName("AppealFullInfoReport")
                .build();
    }




}
