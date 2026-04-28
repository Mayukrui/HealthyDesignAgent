package com.healthydesign.agent.service;

import com.healthydesign.agent.model.CaseRecord;
import com.healthydesign.agent.model.LabResult;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class CaseRepository {

    private final List<CaseRecord> cases = List.of(
            new CaseRecord(
                    "case-ct-001",
                    "门诊样例 A",
                    54,
                    "女",
                    "间断咳嗽两周，偶有低热",
                    "胸部 CT",
                    "右肺上叶见约 8mm 磨玻璃密度小结节，边界尚清，未见明显胸腔积液。",
                    List.of("无明确肿瘤病史", "吸烟史：否认", "近期有上呼吸道感染接触史"),
                    List.of(
                            new LabResult("白细胞", "6.2 x10^9/L", "3.5-9.5", "正常"),
                            new LabResult("C 反应蛋白", "11 mg/L", "<8", "轻度升高"),
                            new LabResult("肿瘤标志物", "阴性", "阴性", "正常")
                    ),
                    "常规随访"
            ),
            new CaseRecord(
                    "case-mri-002",
                    "住院样例 B",
                    67,
                    "男",
                    "右上腹隐痛一月，体重轻度下降",
                    "腹部 MRI",
                    "肝右叶见约 2.1cm 异常信号灶，动脉期轻度强化，门静脉期强化减退不明显。",
                    List.of("乙肝表面抗原阳性 12 年", "长期饮酒已戒", "近期食欲下降"),
                    List.of(
                            new LabResult("ALT", "68 U/L", "9-50", "升高"),
                            new LabResult("AFP", "18 ng/mL", "<10", "轻度升高"),
                            new LabResult("总胆红素", "19 umol/L", "5-21", "正常")
                    ),
                    "建议专科评估"
            ),
            new CaseRecord(
                    "case-us-003",
                    "体检样例 C",
                    42,
                    "女",
                    "体检发现甲状腺结节",
                    "甲状腺超声",
                    "左叶见 6mm 低回声结节，纵横比小于 1，边界规则，未见明确微钙化。",
                    List.of("无声音嘶哑", "无颈部放疗史", "家族甲状腺癌史否认"),
                    List.of(
                            new LabResult("TSH", "2.1 mIU/L", "0.27-4.2", "正常"),
                            new LabResult("FT4", "15 pmol/L", "12-22", "正常")
                    ),
                    "常规门诊"
            )
    );

    public List<CaseRecord> findAll() {
        return cases;
    }

    public Optional<CaseRecord> findById(String id) {
        return cases.stream().filter(item -> item.id().equals(id)).findFirst();
    }
}

