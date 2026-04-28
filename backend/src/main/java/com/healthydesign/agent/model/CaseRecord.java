package com.healthydesign.agent.model;

import java.util.List;

public record CaseRecord(
        String id,
        String patientAlias,
        int age,
        String sex,
        String chiefComplaint,
        String imagingType,
        String imagingFinding,
        List<String> history,
        List<LabResult> labs,
        String urgency
) {
}

