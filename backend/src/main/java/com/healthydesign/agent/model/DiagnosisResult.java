package com.healthydesign.agent.model;

import java.time.Instant;
import java.util.List;

public record DiagnosisResult(
        String id,
        CaseRecord caseRecord,
        String provider,
        Instant createdAt,
        List<AgentTask> workflow,
        String reasoningSummary,
        String diagnosticImpression,
        String riskLevel,
        List<String> recommendations,
        List<String> missingInformation,
        String disclaimer
) {
}

