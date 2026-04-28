package com.healthydesign.agent.model;

public enum AgentRole {
    TASK_SCHEDULER("任务调度 Agent"),
    IMAGING_PREPROCESS("影像预处理 Agent"),
    LESION_ANALYSIS("病灶分析 Agent"),
    MEDICAL_FUSION("多源信息融合 Agent"),
    COMPLIANCE_REVIEW("合规校验 Agent");

    private final String label;

    AgentRole(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}

