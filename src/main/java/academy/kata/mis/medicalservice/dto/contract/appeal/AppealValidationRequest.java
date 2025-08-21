package academy.kata.mis.medicalservice.dto.contract.appeal;

import academy.kata.mis.medicalservice.model.enums.AppealStatus;

import java.util.Set;

public record AppealValidationRequest(Set<Long> appealIds,
                                      AppealStatus requiredStatus, // CLOSED
                                      Long organizationId) {
}