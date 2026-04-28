package com.healthydesign.agent.service;

import com.healthydesign.agent.agent.ComplianceReviewAgent;
import com.healthydesign.agent.agent.ImagingPreprocessAgent;
import com.healthydesign.agent.agent.LesionAnalysisAgent;
import com.healthydesign.agent.agent.MedicalFusionAgent;
import com.healthydesign.agent.agent.TaskSchedulerAgent;
import com.healthydesign.agent.model.AgentTask;
import com.healthydesign.agent.model.CaseRecord;
import com.healthydesign.agent.model.DiagnosisRequest;
import com.healthydesign.agent.model.DiagnosisResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DiagnosisService {

    private final CaseRepository caseRepository;
    private final TaskSchedulerAgent taskSchedulerAgent;
    private final ImagingPreprocessAgent imagingPreprocessAgent;
    private final LesionAnalysisAgent lesionAnalysisAgent;
    private final MedicalFusionAgent medicalFusionAgent;
    private final ComplianceReviewAgent complianceReviewAgent;
    private final ClaudeGateway claudeGateway;
    private final Map<String, DiagnosisResult> results = new LinkedHashMap<>();

    public DiagnosisService(
            CaseRepository caseRepository,
            TaskSchedulerAgent taskSchedulerAgent,
            ImagingPreprocessAgent imagingPreprocessAgent,
            LesionAnalysisAgent lesionAnalysisAgent,
            MedicalFusionAgent medicalFusionAgent,
            ComplianceReviewAgent complianceReviewAgent,
            ClaudeGateway claudeGateway
    ) {
        this.caseRepository = caseRepository;
        this.taskSchedulerAgent = taskSchedulerAgent;
        this.imagingPreprocessAgent = imagingPreprocessAgent;
        this.lesionAnalysisAgent = lesionAnalysisAgent;
        this.medicalFusionAgent = medicalFusionAgent;
        this.complianceReviewAgent = complianceReviewAgent;
        this.claudeGateway = claudeGateway;
    }

    public DiagnosisResult run(DiagnosisRequest request) {
        CaseRecord caseRecord = caseRepository.findById(request.caseId())
                .orElseThrow(() -> new IllegalArgumentException("Case not found: " + request.caseId()));

        List<AgentTask> workflow = new ArrayList<>();
        workflow.add(taskSchedulerAgent.run(caseRecord, request.clinicianQuestion(), workflow));
        workflow.add(imagingPreprocessAgent.run(caseRecord, request.clinicianQuestion(), workflow));
        workflow.add(lesionAnalysisAgent.run(caseRecord, request.clinicianQuestion(), workflow));
        workflow.add(medicalFusionAgent.run(caseRecord, request.clinicianQuestion(), workflow));
        workflow.add(complianceReviewAgent.run(caseRecord, request.clinicianQuestion(), workflow));

        String draftReasoning = buildReasoningSummary(caseRecord, workflow);
        String reasoningSummary = claudeGateway.polishReasoning(draftReasoning);
        DiagnosisResult result = new DiagnosisResult(
                "diag-" + UUID.randomUUID().toString().substring(0, 8),
                caseRecord,
                claudeGateway.providerLabel(),
                Instant.now(),
                workflow,
                reasoningSummary,
                impressionFor(caseRecord),
                riskLevelFor(caseRecord),
                recommendationsFor(caseRecord),
                missingInformationFor(caseRecord),
                "本系统仅用于医疗辅助诊断流程演示，所有病例均为模拟数据，输出不能替代执业医生的诊断和治疗决策。"
        );
        results.put(result.id(), result);
        return result;
    }

    public DiagnosisResult findResult(String id) {
        DiagnosisResult result = results.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Diagnosis result not found: " + id);
        }
        return result;
    }

    private String buildReasoningSummary(CaseRecord caseRecord, List<AgentTask> workflow) {
        String outputs = workflow.stream()
                .map(task -> task.role().label() + "：" + task.output())
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");

        return "围绕“" + caseRecord.chiefComplaint() + "”，系统先确认影像可用性，再抽取病灶风险信号，随后用长链推理把病史和检验结果放在同一条逻辑线上交叉验证。"
                + "\n" + outputs
                + "\n最终只形成辅助诊断倾向，并把复核、随访和补充信息作为结论的一部分。";
    }

    private String impressionFor(CaseRecord caseRecord) {
        return switch (caseRecord.id()) {
            case "case-mri-002" -> "肝内异常信号灶，结合慢性乙肝背景需进一步鉴别，建议肝胆专科复核。";
            case "case-ct-001" -> "右肺上叶小磨玻璃结节，炎症后改变与早期结节性病变均需纳入随访判断。";
            default -> "左叶小甲状腺结节，当前模拟信息提示低风险倾向，建议按门诊规范随访。";
        };
    }

    private String riskLevelFor(CaseRecord caseRecord) {
        return switch (caseRecord.id()) {
            case "case-mri-002" -> "中等风险";
            case "case-ct-001" -> "低到中等风险";
            default -> "低风险";
        };
    }

    private List<String> recommendationsFor(CaseRecord caseRecord) {
        return switch (caseRecord.id()) {
            case "case-mri-002" -> List.of("建议肝胆专科门诊或 MDT 复核", "补充增强 MRI/动态随访对比", "结合乙肝病毒载量和肝纤维化评估");
            case "case-ct-001" -> List.of("建议 3-6 个月低剂量 CT 随访", "如症状持续或结节变化，及时呼吸专科复核", "结合感染指标复查");
            default -> List.of("建议 6-12 个月超声随访", "如出现声音嘶哑或快速增大，提前就诊", "继续观察甲状腺功能");
        };
    }

    private List<String> missingInformationFor(CaseRecord caseRecord) {
        return switch (caseRecord.id()) {
            case "case-mri-002" -> List.of("既往影像对比", "HBV DNA", "肝硬化程度评估");
            case "case-ct-001" -> List.of("既往胸部 CT", "结节薄层重建图像", "近期感染治疗经过");
            default -> List.of("TI-RADS 分级原始表述", "结节血流信号", "既往超声对比");
        };
    }
}
