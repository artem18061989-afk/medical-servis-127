package academy.kata.mis.medicalservice.dto.request;

import academy.kata.mis.medicalservice.model.enums.ReportFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateReportForPatientsRequest(
        @NotNull long doctorId,
        @NotNull ReportFormat reportFormat,
        @NotNull List<Long> doctorsId,
        @NotNull LocalDate dateStart,
        @NotNull LocalDate dateEnd
) {}
