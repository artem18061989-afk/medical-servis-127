package academy.kata.mis.medicalservice.controller.outer.doctor;

import academy.kata.mis.auditclient.enums.EventType;
import academy.kata.mis.auditclient.enums.Status;
import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.contract.doctor.DeleteVisitResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetVisitFullInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetVisitInfoResp;
import academy.kata.mis.medicalservice.dto.contract.doctor.UpdateVisitResp;
import academy.kata.mis.medicalservice.dto.entity.visit.UpdateVisitReq;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitDto;
import academy.kata.mis.medicalservice.model.entity.*;
import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.service.VisitBusinessService;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/medical/doctor/visit")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
public class DoctorVisitRestController {
    private final KafkaAuditMessageClient kafkaAuditMessageClient;
    private final VisitService visitService;
    private final VisitBusinessService visitBusinessService;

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
    public UpdateVisitResp updateVisit(@RequestBody UpdateVisitReq request,
                                       Principal principal) {
        UUID currentUserId = UUID.fromString(principal.getName());

        //визит существует
        Visit visit = visitService.findByVisitId(request.visitId())
                .orElseThrow(() -> new IllegalArgumentException("Visit not found"));

        //юзер доктор из визита
            Doctor doctor = visit.getDoctor();
        if (doctor == null || !doctor.getUserId().equals(currentUserId)) {
            log.error("Пользователь {} не является доктором визита {}", currentUserId, request.visitId());
            throw new AccessDeniedException("Пользователь не является доктором визита");
        }

        //обращение не заблокировано
            Appeal appeal = visit.getAppeal();
        if (appeal == null || appeal.getStatus() == AppealStatus.BLOCKED) {
            log.error("Обращение заблокировано: appeal={}", appeal);
            throw new IllegalStateException("Обращение заблокировано");
        }

        //услуги
        List<MedicalServiceDep> services = visitService.findMedicalServiceDepsById(request.medicalServicesDepIds());
        if (services.isEmpty()) {
            log.error("Услуги не найдены. Запрошенные IDs: {}", request.medicalServicesDepIds());
            throw new IllegalArgumentException("Услуги не найдены");
        }
        for (MedicalServiceDep s : services) {
            if (!Objects.equals(s.getDepartment().getDepartmentId(), doctor.getDepartment().getDepartmentId())) {
                log.error(
                        "Услуга не принадлежит отделению доктора. " +
                                "visitId={}, doctorUserId={}, doctorDepartmentId={}, serviceId={}, serviceDepartmentId={}",
                        request.visitId(),
                        currentUserId,
                        doctor.getDepartment().getDepartmentId(),
                        s.getId(),
                        s.getDepartment().getDepartmentId()
                );
                throw new IllegalArgumentException("Услуга " + s.getId() + " не принадлежит отделению доктора");
            }
            if (s.getUsableStatus() != UsableStatus.ENABLE) {
                log.error(
                        "Услуга неактивна. visitId={}, doctorUserId={}, serviceId={}, serviceStatus={}",
                        request.visitId(),
                        currentUserId,
                        s.getId(),
                        s.getUsableStatus()
                );
                throw new IllegalArgumentException("Услуга " + s.getId() + " неактивна");
            }
        }

        VisitDto visitDto = visitBusinessService.updateVisit(visit, services, request.isClosed());
        Long orgId = visit.getDoctor().getDepartment().getMedicalOrganization().getMedicalOrganizationId();

        kafkaAuditMessageClient.sendMessage(
                kafkaAuditMessageClient.createAuditMessageDto(
                        orgId,
                        EventType.MANUAL,
                        UUID.randomUUID().toString(),
                        appName,
                        "Доктор обновил посещение",
                        String.format("doctorId=%s, visitId=%d", currentUserId, visit.getId()),
                        visitDto.toString(),
                        Status.SUCCESS
                )
        );
        log.info(
                "Ответ отправлен: UpdateVisitResp. visitId={}, doctorUserId={}, response={}",
                visit.getId(),
                currentUserId,
                visitDto
        );
        return new UpdateVisitResp(visitDto);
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
        public DeleteVisitResp deleteVisit ( long doctorId,
        long visitId){
            return null;
        }
    }
