package academy.kata.mis.medicalservice.dto.contract.service;

import lombok.Builder;

import java.time.LocalDate;
import java.util.Set;

@Builder
public record MedicalServiceOrgRequest(Long orgId,
                                       Set<Long> medicalServiceIds,
                                       LocalDate createAppeal,
                                       LocalDate closeAppeal) {
}

