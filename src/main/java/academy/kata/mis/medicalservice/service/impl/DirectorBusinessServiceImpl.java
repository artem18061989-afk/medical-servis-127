package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.director.GetReportResp;
import academy.kata.mis.medicalservice.dto.request.ReportGenerationRequest;
import academy.kata.mis.medicalservice.kafka.service.KafkaReportService;
import academy.kata.mis.medicalservice.messaging.KafkaReportLinkConsumer;
import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.repository.VisitRepository;
import academy.kata.mis.medicalservice.service.DirectorBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DirectorBusinessServiceImpl implements DirectorBusinessService {
    private final VisitRepository visitRepository;
    private final AppealRepository appealRepository;
    private final KafkaReportService kafkaReportService; //TODO: Сервис для генерации отчётов
    private final KafkaReportLinkConsumer reportLinkConsumer;

    /*
    Метод:
    - собирает все посещения, в которых участвовали переданные врачи в указанный диапазон дней
    - 1 высчитывает сколько посещений было у каждого доктора в указанный период
    - 2 высчитывает сколько посещений было в каждом отделении в указанный период
    - 3 высчитывает сколько было уникальных пациентов у переданных докторов за указанный период в разрезе организации
    - 4 высчитывает сколько было создано и закрыто обращений у переданных докторов за указанный период в разрезе организации
    */
    @Override
    @Transactional(readOnly = true)
    public GetReportResp createReportDoctorVisitsDuringTimePeriod(long doctorId,
                                                                  UUID doctorUuid,
                                                                  Long organizationId,
                                                                  ReportFormat reportFormat,
                                                                  List<Long> doctorsId,
                                                                  LocalDate dateStart,
                                                                  LocalDate dateEnd) {

        LocalDateTime startDateTime = dateStart.atStartOfDay();
        LocalDateTime endDateTime = dateEnd.plusDays(1).atStartOfDay();

        // 1 Посещения по докторам
        Map<Long, Long> visitsCountByDoctor = visitRepository
                .countVisitsByDoctor(doctorsId, startDateTime, endDateTime)
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1])
                );

        // 2 Посещения по отделениям
        Map<Long, Long> visitsCountByDepartment = visitRepository
                .countVisitsByDepartment(doctorsId, startDateTime, endDateTime)
                .stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1])
                );

        // 3 Уникальные пациенты по организациям
        Map<Long, Integer> uniquePatientsCountByOrg = visitRepository
                .countUniquePatientsByOrg(doctorsId, startDateTime, endDateTime)
                .stream()
                .filter(r -> r[0] != null)
                .collect(Collectors.toMap(
                        r -> ((Number) r[0]).longValue(),
                        r -> ((Number) r[1]).intValue()
                ));

        // 4.1 Считаем обращения, СОЗДАННЫЕ в периоде
        Map<Long, Long> createdAppealsByOrg = appealRepository
                .countCreatedByOrganization(doctorsId, startDateTime, endDateTime, dateStart, dateEnd)
                .stream()
                .filter(row -> row[0] != null)
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> ((Number) row[1]).longValue()
                ));

        // 4.2 Считаем обращения, ЗАКРЫТЫЕ в периоде
        Map<Long, Long> closedAppealsByOrg = appealRepository
                .countClosedByOrganization(doctorsId, startDateTime, endDateTime, dateStart, dateEnd)
                .stream()
                .filter(row -> row[0] != null)
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> ((Number) row[1]).longValue()
                ));

        ReportGenerationRequest request = ReportGenerationRequest.builder()
                .requestName("ReportGenerationRequest")
                .ownerUuid(doctorUuid)
                .organizationId(organizationId)
                .reportFormat(reportFormat)
                .doctorsId(doctorsId)
                .dateStart(dateStart)
                .dateEnd(dateEnd)
                .visitsCountByDoctor(visitsCountByDoctor)
                .visitsCountByDepartment(visitsCountByDepartment)
                .uniquePatientsCountByOrg(uniquePatientsCountByOrg)
                .createdAppealsByOrg(createdAppealsByOrg)
                .closedAppealsByOrg(closedAppealsByOrg)
                .build();
        try {
            kafkaReportService.requestReportGeneration(request);
        } catch (Exception e) {
            log.error("Failed to generate report for the doctor with {}, error: ", doctorId, e);
            throw new RuntimeException("Report generation failed", e);
        }
        URI fileUrl = reportLinkConsumer.waitForReportLink(doctorId)
                .orTimeout(30, TimeUnit.SECONDS)
                .join();

        return new GetReportResp(fileUrl);
    }
}
