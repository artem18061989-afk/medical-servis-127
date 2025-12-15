package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.director.GetReportResp;
import academy.kata.mis.medicalservice.dto.entity.service.ReportRequest;
import academy.kata.mis.medicalservice.dto.entity.service.ReportServicesWithTime;
import academy.kata.mis.medicalservice.dto.entity.service.ServiceReportDto;
import academy.kata.mis.medicalservice.dto.entity.service.ServiceShortDto;
import academy.kata.mis.medicalservice.dto.request.ReportGenerationRequest;
import academy.kata.mis.medicalservice.feign.EconomicFeignClient;
import academy.kata.mis.medicalservice.feign.ReportFeignClient;
//import academy.kata.mis.medicalservice.kafka.service.KafkaReportService; todo mis-117
import academy.kata.mis.medicalservice.mapper.VisitMapper;
import academy.kata.mis.medicalservice.messaging.KafkaReportLinkConsumer;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import academy.kata.mis.medicalservice.model.exception.BadParamException;
import academy.kata.mis.medicalservice.repository.AppealRepository;
import academy.kata.mis.medicalservice.repository.VisitRepository;
import academy.kata.mis.medicalservice.service.DirectorBusinessService;
import academy.kata.mis.medicalservice.service.VisitService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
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
//    private final KafkaReportService kafkaReportService; todo mis-117
    private final KafkaReportLinkConsumer reportLinkConsumer;
    private final VisitService visitService;
    private final EconomicFeignClient economicFeignClient;
    private final ReportFeignClient reportFeignClient;
    private final VisitMapper visitMapper;

    /*
    Метод:
    - Собирает посещения по заданным в параметрах запроса параметрам
    - Посещения собираются с пагинацией по 200 штук за обращение в базу
    - Маппит посещения до списка услуг
    - Отправляет список услуг в экономический сервис для получения цен на момент оказания услуг
    - Передает Дто услуг с ценами в репорт-сервис для формирования отчета и группировки по докторам/департаментам/организациям
    - Возвращает ссылку из file-api service на документ в базе
     */
    @Override
    public GetReportResp createDoctorsReportAndPutInDatabase(Long doctorId,
                                                             List<Long> doctorsId,
                                                             LocalDate startDate,
                                                             LocalDate endDate,
                                                             ReportFormat reportFormat) {


        int pageCounter = 0;
        Slice<Visit> visits;
        List<ServiceReportDto> reportDto = new ArrayList<>();

        do {

            visits = visitService.getVisitsPerTime(doctorsId, startDate, endDate, pageCounter);
            pageCounter++;
            List<Visit> currentVisits = visits.toList();

            if (currentVisits.isEmpty()) {
                log.error("Не найдено визитов под заданные параметры");
                throw new BadParamException("Не найдено визитов под заданные параметры");
            }

            List<ServiceShortDto> serviceShortDtos = visitMapper.getServicesFromVisits(currentVisits);
            List<ServiceReportDto> servicesWithPrices = economicFeignClient.getServicesWithPrices(new ReportServicesWithTime(serviceShortDtos, startDate, endDate));
            reportDto.addAll(servicesWithPrices);

        } while (visits.hasNext());
        String resultUrl = this.sendReportToReportService(new ReportRequest(reportDto, doctorId), reportFormat);
        return new GetReportResp(URI.create(resultUrl));
    }

    /*
    Метод:
    Направляет дто из списка услуг с ценами и айди запрашивающего репорт в репорт-сервис на формирование
     */
    private String sendReportToReportService(ReportRequest requestData, ReportFormat reportFormat) {
        if (reportFormat.equals(ReportFormat.EXCEL)) {
            return reportFeignClient.createExcelReportAndSendToFileApiService(requestData);
        } else if (reportFormat.equals(ReportFormat.PDF)) {
            return reportFeignClient.createPdfReportAndSendToFileApiService(requestData);
        } else {
            return null;
        }
    }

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
//            kafkaReportService.requestReportGeneration(request); todo mis-117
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
