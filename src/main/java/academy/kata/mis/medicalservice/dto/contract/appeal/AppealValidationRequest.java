package academy.kata.mis.medicalservice.dto.contract.appeal;

import academy.kata.mis.medicalservice.model.enums.AppealStatus;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record AppealValidationRequest(@NotNull Set<Long> appealIds,
                                      @NotNull AppealStatus requiredStatus, // CLOSED
                                      @NotNull Long organizationId) {
}