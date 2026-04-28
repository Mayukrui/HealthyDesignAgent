package com.healthydesign.agent.model;

public record LabResult(
        String name,
        String value,
        String reference,
        String flag
) {
}

