package com.healthydesign.agent.agent;

import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;

import java.util.List;

public interface DiagnosticAgent {

    AgentTask run(CaseRecord caseRecord, String clinicianQuestion, List<AgentTask> previousTasks);
}

