package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.director.GetReportResp;
import academy.kata.mis.medicalservice.model.enums.ReportFormat;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DirectorBusinessService {
    GetReportResp createReportDoctorVisitsDuringTimePeriod(long doctorId,
                                                           UUID doctorUuid,
                                                           Long organizationId,
                                                           ReportFormat reportFormat,
                                                           List<Long> doctorsId,
                                                           LocalDate dateStart,
                                                           LocalDate dateEnd);

    public GetReportResp createDoctorsReportAndPutInDatabase(Long doctorId,
                                                             List<Long> doctorsId,
                                                             LocalDate startDate,
                                                             LocalDate endDate,
                                                             ReportFormat reportFormat);

}
