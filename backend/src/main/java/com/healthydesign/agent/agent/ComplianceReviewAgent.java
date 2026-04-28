package com.healthydesign.agent.agent;

import com.healthydesign.agent.model.AgentRole;
import com.healthydesign.agent.model.AgentStatus;
import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ComplianceReviewAgent implements DiagnosticAgent {

    @Override
    public AgentTask run(CaseRecord caseRecord, String clinicianQuestion, List<AgentTask> previousTasks) {
        return new AgentTask(
                AgentRole.COMPLIANCE_REVIEW,
                AgentStatus.WARNING,
                "检查诊断措辞、风险提示和缺失信息",
                "已将结论限定为辅助分析，不替代医生诊断；报告需要保留复查、专科会诊和补充检查建议。",
                0.9,
                List.of("禁止输出确定性诊断", "需要医生复核", "不处理真实患者隐私数据")
        );
    }
}

