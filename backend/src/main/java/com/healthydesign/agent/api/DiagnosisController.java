package com.healthydesign.agent.api;

import com.healthydesign.agent.model.CaseRecord;
import com.healthydesign.agent.model.DiagnosisRequest;
import com.healthydesign.agent.model.DiagnosisResult;
import com.healthydesign.agent.model.ProjectIntro;
import com.healthydesign.agent.service.CaseRepository;
import com.healthydesign.agent.service.DiagnosisService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DiagnosisController {

    private final CaseRepository caseRepository;
    private final DiagnosisService diagnosisService;

    public DiagnosisController(CaseRepository caseRepository, DiagnosisService diagnosisService) {
        this.caseRepository = caseRepository;
        this.diagnosisService = diagnosisService;
    }

    @GetMapping("/cases")
    public List<CaseRecord> cases() {
        return caseRepository.findAll();
    }

    @PostMapping("/diagnosis/run")
    public DiagnosisResult run(@Valid @RequestBody DiagnosisRequest request) {
        return diagnosisService.run(request);
    }

    @GetMapping("/diagnosis/{id}")
    public DiagnosisResult result(@PathVariable String id) {
        return diagnosisService.findResult(id);
    }

    @GetMapping("/intro")
    public ProjectIntro intro() {
        return new ProjectIntro(
                "这个项目想解决的是一个很现实的问题：医生看一个病例时，影像、病史、检验和风险提醒经常散在不同地方。系统先帮人把信息理顺，把重点拎出来，让医生少花时间做重复整理，多把精力放在判断本身。",
                "核心流程是多 Agent 协作。任务调度 Agent 先拆需求，再让影像预处理、病灶分析、多源融合、合规校验四个 Agent 依次工作。最后系统用一条长链推理摘要把影像特征、病史和检验结果串起来，但只给辅助诊断倾向，不替代医生下结论。"
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("message", exception.getMessage()));
    }
}

