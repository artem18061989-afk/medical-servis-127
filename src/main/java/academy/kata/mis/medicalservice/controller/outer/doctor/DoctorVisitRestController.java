package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.DeleteVisitResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetVisitFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetVisitInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.UpdateVisitResp;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.repository.MedicalServiceDepRepository;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.VisitBusinessService;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.security.Principal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/medical/doctor/visit")
public class DoctorVisitRestController {
    private final VisitBusinessService visitBusinessService;
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final VisitService visitService;
    private final DoctorService doctorService;
    private final MedicalServiceDepRepository medicalServiceDepRepository;
    private final PersonFeignClient personFeignClient;
    private final StructureFeignClient structureFeignClient;

    public DoctorVisitRestController(VisitBusinessService visitBusinessService, KafkaAuditMessageClient kafkaAuditMessageClient,
                                     VisitService visitService, DoctorService doctorService,
                                     MedicalServiceDepRepository medicalServiceDepRepository,
                                     PersonFeignClient personFeignClient, StructureFeignClient structureFeignClient) {
        this.visitBusinessService = visitBusinessService;
        this.kafkaAuditMessageClient = kafkaAuditMessageClient;
        this.visitService = visitService;
        this.doctorService = doctorService;
        this.medicalServiceDepRepository = medicalServiceDepRepository;
        this.personFeignClient = personFeignClient;
        this.structureFeignClient = structureFeignClient;
    }

    @Value("${spring.application.name}")
    private String appName;

    /*
         доктор получает информацию по посещению

         необходимо проверить:
          - посещение существует
          - в mis_structure_service у Employee стауеттус сотрудника EmployeeStatus.WORK
          - посещение и авторизованный доктор из одной организации
         необходимо:
          - вернуть информацию по посещению
         */
    public GetVisitInfoResp getVisitInfo(Long visitId) {
        return null;
    }

    /* todo Юлия Ирдуганова
     доктор получает полную информацию по посещению
     выполнить задачу в 2 этапа:
     1 этап - не делать запросы в другие микросервисы (если в текужеи сервисе нет инфы например по имени доктора то сэтишь null) + написать тесты
     2 этап - сделать запросы в другие микросервисы и вернуть полный респонс + поправить тесты

     необходимо проверить:
      - посещение существует
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
      - посещение и авторизованный доктор из одной организации
     необходимо:
      - вернуть информацию по посещению
     */
    public GetVisitFullInfoResp getVisitFullInfo(long visitId) {
        return null;
    }

    /* todo Миляуша Яруллина
     доктор обновляет посещение

     необходимо проверить:
      - посещение существует
      - авторизованный пользователь является доктором из посещения
      - обращение к которому принадлежит посещение не имеет статус AppealStatus.BLOCKED
      - переданные id MedicalServiceDep существуют в отделении доктора и имеют статус UsableStatus.ENABLE
     необходимо:
      - связать переданные услуги с переданным посещением, если были другие услуги то должны остаться только переданные
      - если isClosed == true, то обращению в котором находится посещение установить статус AppealStatus.CLOSED
      - если isClosed == false, то обращению в котором находится посещение установить статус AppealStatus.OPEN
      - отправить событие в аудит
     */
    @PutMapping("/update")
    public UpdateVisitResp updateVisit(@RequestParam long visitId,
                                       @RequestParam List<Long> medicalServicesDepIds,
                                       @RequestParam boolean isClosed,
                                       Principal principal) {

        UUID currentUserId = UUID.fromString(principal.getName());

        Visit visit = visitService.findByVisitId(visitId)
                .orElseThrow(() -> new IllegalArgumentException("Visit not found"));


        Appeal appeal = visit.getAppeal();
        if (appeal == null || appeal.getStatus() == AppealStatus.BLOCKED) {
            throw new IllegalStateException("Обращение недоступно или заблокировано");
        }

        Doctor doctor = visit.getDoctor();
        Hibernate.initialize(doctor);
        Hibernate.initialize(doctor.getDepartment());

        if (doctor == null) {
            throw new NotFoundException("Доктор, связанный с визитом, не найден");
        }
        if (!doctor.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Авторизованный пользователь не является доктором этого визита");
        }

        List<MedicalServiceDep> services = medicalServiceDepRepository.findAllById(medicalServicesDepIds);
        if (services.size() != medicalServicesDepIds.size()) {
            throw new IllegalArgumentException("Некоторые услуги не найдены");
        }
        for (MedicalServiceDep s : services) {
            Hibernate.initialize(s.getDepartment());
            if (s.getDepartment().getDepartmentId() != doctor.getDepartment().getDepartmentId()) {
                throw new IllegalArgumentException("Услуга " + s.getId() + " не принадлежит отделению доктора");
            }
            if (s.getUsableStatus() != UsableStatus.ENABLE) {
                throw new IllegalArgumentException("Услуга " + s.getId() + " неактивна");
            }
        }
        visit.setMedicalServicesDep(services);
        appeal.setStatus(isClosed ? AppealStatus.CLOSED : AppealStatus.OPEN);
        visitService.saveVisit(visit);

        VisitDto visitDto = VisitDto.builder()
                .visitId(visit.getId())
                .visitTime(visit.getVisitTime())
                .doctor(DoctorShortDto.builder()
                        .doctorId(doctor.getEmployeeId())
                        .person(personFeignClient.getPersonShortDto(doctor.getPersonId()))
                        .position(structureFeignClient.findPositionShortDtoByEmployeeId(doctor.getEmployeeId()))
                        .build())
                .medicalServices(services.stream()
                        .map(ms -> MedicalServiceDepShortDto.builder()
                                .serviceDepId(ms.getId())
                                .serviceId(ms.getMedicalService().getMedicalServiceId())
                                .name(ms.getMedicalService().getName())
                                .identifier(ms.getMedicalService().getIdentifier())
                                .build())
                        .toList())
                .build();

        UpdateVisitResp resp = new UpdateVisitResp(visitDto);

        Long orgId = doctor.getDepartment().getMedicalOrganization().getMedicalOrganizationId();
        if (resp != null) {
            try {
                kafkaAuditMessageClient.sendMessage(
                        kafkaAuditMessageClient.createAuditMessageDto(
                                orgId,
                                EventType.MANUAL,
                                UUID.randomUUID().toString(),
                                appName,
                                "Доктор обновил посещение",
                                "doctorId=" + currentUserId + ", visitId=" + visitId,
                                resp.toString(),
                                Status.SUCCESS
                        )
                );
            } catch (Exception e) {
                log.error("[updateVisit] Ошибка при отправке в Kafka: {}", e.getMessage(), e);
            }
        }
        return resp;
    }
    /*
     доктор удаляет посещение

     необходимо проверить:
      - доктор существует
      - посещение существует
      - авторизованный пользователь является переданным доктором
      - обращение к которому принадлежит посещение не имеет статус AppealStatus.BLOCKED
      - в посещении оказывал услуги переданный доктор
      - в mis_structure_service у Employee статус сотрудника EmployeeStatus.WORK
     необходимо:
      - удалить переданное посещение
      - отправить событие в аудит
     */
    public DeleteVisitResp deleteVisit(long doctorId,
                                       long visitId) {
        return null;
    }


}
