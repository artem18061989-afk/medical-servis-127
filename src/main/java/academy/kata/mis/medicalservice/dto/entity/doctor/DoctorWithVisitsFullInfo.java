package academy.kata.mis.medicalservice.dto.entity.doctor;

import academy.kata.mis.medicalservice.dto.entity.visit.VisitTimeAndMedServices;
import lombok.Builder;

import java.util.Set;

@Builder
public record DoctorWithVisitsFullInfo(long employeeId,
                                       long personId,
                                       long departmentId,
                                       long medicalOrganizationId,
                                       Set<VisitTimeAndMedServices> visits) {
}
