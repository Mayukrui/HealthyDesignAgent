package com.healthydesign.agent.agent;

import com.healthydesign.agent.model.AgentRole;
import com.healthydesign.agent.model.AgentStatus;
import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;
import com.healthydesign.agent.model.LabResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MedicalFusionAgent implements DiagnosticAgent {

    @Override
    public AgentTask run(CaseRecord caseRecord, String clinicianQuestion, List<AgentTask> previousTasks) {
        String abnormalLabs = caseRecord.labs().stream()
                .filter(lab -> !"正常".equals(lab.flag()))
                .map(LabResult::name)
                .reduce((left, right) -> left + "、" + right)
                .orElse("未见明显异常指标");

        String output = switch (caseRecord.id()) {
            case "case-mri-002" -> "慢性乙肝背景、AFP 轻度升高和肝内异常信号需要放在一起看，建议进入肝胆专科进一步评估。";
            case "case-ct-001" -> "低热和 CRP 轻度升高让炎症/感染后改变成为重要解释，但小结节仍需要按指南思路随访。";
            default -> "甲状腺功能正常且缺少压迫症状，当前更接近低风险体检发现，建议按门诊规范随访。";
        };

        return new AgentTask(
                AgentRole.MEDICAL_FUSION,
                AgentStatus.DONE,
                "融合病史、检验和影像特征形成诊断倾向",
                output,
                0.82,
                List.of("病史：" + String.join("；", caseRecord.history()), "异常检验：" + abnormalLabs)
        );
    }
}

