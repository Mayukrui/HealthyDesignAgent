package com.healthydesign.agent.agent;

import com.healthydesign.agent.model.AgentRole;
import com.healthydesign.agent.model.AgentStatus;
import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TaskSchedulerAgent implements DiagnosticAgent {

    @Override
    public AgentTask run(CaseRecord caseRecord, String clinicianQuestion, List<AgentTask> previousTasks) {
        String question = clinicianQuestion == null || clinicianQuestion.isBlank()
                ? "请评估该病例的影像风险、临床相关性和后续建议。"
                : clinicianQuestion.trim();

        return new AgentTask(
                AgentRole.TASK_SCHEDULER,
                AgentStatus.DONE,
                "解析临床问题并拆分专项任务",
                "已将问题拆为影像质量评估、病灶特征分析、病史检验融合和合规校验四个子任务；当前关注点：" + question,
                0.93,
                List.of(caseRecord.chiefComplaint(), caseRecord.imagingType(), "任务按先影像后融合再合规的顺序执行")
        );
    }
}

