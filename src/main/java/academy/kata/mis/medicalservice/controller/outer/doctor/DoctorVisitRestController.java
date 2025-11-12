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
import academy.kata.mis.medicalservice.service.VisitBusinessService;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/medical/doctor/visit")
@RequiredArgsConstructor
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
    @PreAuthorize("hasAnyAuthority('DOCTOR', 'CHIEF_DOCTOR', 'DIRECTOR')")
    @PutMapping("/update")
    public UpdateVisitResp updateVisit(@RequestBody UpdateVisitReq request,
                                       Principal principal) {

        UUID currentUserId = UUID.fromString(principal.getName());
        if (currentUserId == null) {
            throw new AccessDeniedException("Пользователь не авторизован");
        }
        Visit visit = visitBusinessService.updateVisit(request, currentUserId);

        VisitDto visitDto = visitBusinessService.toDto(visit);

        Long orgId = visit.getDoctor().getDepartment().getMedicalOrganization().getMedicalOrganizationId();
        try {
            kafkaAuditMessageClient.sendMessage(
                    kafkaAuditMessageClient.createAuditMessageDto(
                            orgId,
                            EventType.MANUAL,
                            UUID.randomUUID().toString(),
                            appName,
                            "Доктор обновил посещение",
                            "doctorId=" + currentUserId + ", visitId=" + visit.getId(),
                            visitDto.toString(),
                            Status.SUCCESS
                    )
            );
        } catch (Exception e) {
            log.error("[updateVisit] Ошибка при отправке в Kafka: {}", e.getMessage(), e);

        }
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
