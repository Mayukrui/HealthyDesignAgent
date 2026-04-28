# API

## GET /api/cases

返回模拟病例列表。

## POST /api/diagnosis/run

请求：

```json
{
  "caseId": "case-ct-001",
  "clinicianQuestion": "请评估随访风险"
}
```

返回多 Agent 诊断演示结果，包括 `workflow`、`reasoningSummary`、`diagnosticImpression`、`riskLevel`、`recommendations`、`missingInformation` 和 `disclaimer`。

## GET /api/diagnosis/{id}

按诊断结果 ID 查询本次运行结果。结果保存在内存中，重启后清空。

## GET /api/intro

返回口语化项目简介。

