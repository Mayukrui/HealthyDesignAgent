# Healthy Design Agent

一个 Spring AI + Vue 的医疗辅助诊断多 Agent 演示系统。后端负责病例模拟、任务调度和多 Agent 协作推理，前端负责后台管理式工作流展示。

> 重要说明：本项目只使用模拟数据，只做医疗辅助诊断流程演示，不输出真实医疗建议，不能替代执业医生判断。

## 项目简介

1. 项目解决的核心痛点  
   这个项目想解决的是一个很现实的问题：医生看一个病例时，影像、病史、检验和风险提醒经常散在不同地方。系统先帮人把信息理顺，把重点拎出来，让医生少花时间做重复整理，多把精力放在判断本身。

2. 核心逻辑流  
   核心流程是多 Agent 协作。任务调度 Agent 先拆需求，再让影像预处理、病灶分析、多源医疗信息融合、合规校验四个 Agent 依次工作。最后系统用一条长链推理摘要把影像特征、病史和检验结果串起来，但只给辅助诊断倾向，不替代医生下结论。

## 功能

- 后端提供 `/api/cases`、`/api/diagnosis/run`、`/api/diagnosis/{id}`、`/api/intro`。
- 内置 3 个克制的模拟病例，覆盖胸部 CT、腹部 MRI、甲状腺超声。
- 5 类 Agent 串行协作：任务调度、影像预处理、病灶分析、多源融合、合规校验。
- Claude 接口通过 Spring AI `ChatModel` 预留；默认使用 mock provider，无 API key 也能运行。
- Vue 管理台展示病例列表、工作流时间线、风险等级、推理摘要、缺失信息和报告草稿导出。
- `assets/chatgpt-subscription-sample.png` 是带 `SAMPLE / DEMO` 水印的 ChatGPT 订阅账单样例图，订阅用户为 `MonkQuQ`。

## 运行

要求：

- JDK 17+
- Maven 3.6+
- Node.js 18+

后端：

```bash
cd backend
mvn spring-boot:run
```

前端：

```bash
cd frontend
npm install
npm run dev
```

打开 `http://localhost:5173`。

## Claude 预留配置

默认配置在 `backend/src/main/resources/application.yml`：

```yaml
healthy-design:
  llm:
    provider: mock
    claude:
      model: claude-3-5-sonnet-latest
      api-key: ${ANTHROPIC_API_KEY:}
```

当前代码通过 Spring AI `ChatModel` 做了注入预留。后续如果要启用 Claude，可加入 Anthropic starter/model 依赖并提供 `ChatModel` Bean，然后将 `healthy-design.llm.provider` 改为 `claude`。

## 测试

```bash
mvn test
cd frontend
npm run build
```

已验证：

- 后端多 Agent workflow 会生成 5 个步骤。
- 无 Claude API key 时使用 mock provider。
- 前端 TypeScript 检查和生产构建通过。

