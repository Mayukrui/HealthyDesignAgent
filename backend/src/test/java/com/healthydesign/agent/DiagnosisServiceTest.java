package com.healthydesign.agent;

import com.healthydesign.agent.model.DiagnosisRequest;
import com.healthydesign.agent.model.DiagnosisResult;
import com.healthydesign.agent.service.DiagnosisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DiagnosisServiceTest {

    @Autowired
    private DiagnosisService diagnosisService;

    @Test
    void runsCompleteMultiAgentWorkflowWithMockProvider() {
        DiagnosisResult result = diagnosisService.run(new DiagnosisRequest("case-ct-001", "请评估随访风险"));

        assertThat(result.provider()).isEqualTo("Mock reasoning provider");
        assertThat(result.workflow()).hasSize(5);
        assertThat(result.reasoningSummary()).contains("长链").doesNotContain("确诊");
        assertThat(result.disclaimer()).contains("不能替代执业医生");
        assertThat(result.missingInformation()).isNotEmpty();
    }

    @Test
    void storesDiagnosisResultForLaterLookup() {
        DiagnosisResult created = diagnosisService.run(new DiagnosisRequest("case-us-003", null));

        DiagnosisResult fetched = diagnosisService.findResult(created.id());

        assertThat(fetched.id()).isEqualTo(created.id());
        assertThat(fetched.caseRecord().id()).isEqualTo("case-us-003");
    }
}

