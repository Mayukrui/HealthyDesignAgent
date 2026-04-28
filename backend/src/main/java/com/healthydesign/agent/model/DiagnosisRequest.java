package com.healthydesign.agent.model;

import jakarta.validation.constraints.NotBlank;

public record DiagnosisRequest(
        @NotBlank String caseId,
        String clinicianQuestion
) {
}

