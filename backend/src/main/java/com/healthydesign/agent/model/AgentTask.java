package com.healthydesign.agent.model;

import java.util.List;

public record AgentTask(
        AgentRole role,
        AgentStatus status,
        String objective,
        String output,
        double confidence,
        List<String> evidence
) {
}

