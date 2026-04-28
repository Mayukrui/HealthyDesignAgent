package com.healthydesign.agent.agent;

import com.healthydesign.agent.model.AgentRole;
import com.healthydesign.agent.model.AgentStatus;
import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ImagingPreprocessAgent implements DiagnosticAgent {

    @Override
    public AgentTask run(CaseRecord caseRecord, String clinicianQuestion, List<AgentTask> previousTasks) {
        return new AgentTask(
                AgentRole.IMAGING_PREPROCESS,
                AgentStatus.DONE,
                "标准化影像描述并评估可用性",
                "影像资料可用于初步辅助分析，已完成序列/窗宽窗位归一化假设、噪声检查和关键描述抽取。",
                0.88,
                List.of(caseRecord.imagingType(), caseRecord.imagingFinding(), "未发现影响演示判断的严重质量问题")
        );
    }
}

