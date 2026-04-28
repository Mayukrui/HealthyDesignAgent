package com.healthydesign.agent.agent;

import com.healthydesign.agent.model.AgentRole;
import com.healthydesign.agent.model.AgentStatus;
import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LesionAnalysisAgent implements DiagnosticAgent {

    @Override
    public AgentTask run(CaseRecord caseRecord, String clinicianQuestion, List<AgentTask> previousTasks) {
        String output;
        double confidence;
        if (caseRecord.id().contains("mri")) {
            output = "病灶存在强化模式和慢性肝病背景，需要考虑良恶性鉴别，不能只凭单次 MRI 下结论。";
            confidence = 0.81;
        } else if (caseRecord.id().contains("ct")) {
            output = "小磨玻璃结节尺寸较小，当前更适合结合感染背景与随访影像观察变化。";
            confidence = 0.84;
        } else {
            output = "结节形态偏规则，未见高危超声特征，当前风险信号不强。";
            confidence = 0.86;
        }

        return new AgentTask(
                AgentRole.LESION_ANALYSIS,
                AgentStatus.DONE,
                "抽取病灶位置、大小、形态和风险信号",
                output,
                confidence,
                List.of(caseRecord.imagingFinding())
        );
    }
}

