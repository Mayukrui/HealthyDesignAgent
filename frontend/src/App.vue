<template>
  <main class="app-shell">
    <aside class="case-rail">
      <div class="brand-row">
        <Activity class="brand-icon" :size="22" />
        <div>
          <h1>Healthy Design Agent</h1>
          <p>医疗辅助诊断多 Agent 工作台</p>
        </div>
      </div>

      <section class="panel intro-panel" v-if="intro">
        <h2>项目简介</h2>
        <p>{{ intro.painPoint }}</p>
        <p>{{ intro.coreFlow }}</p>
      </section>

      <section class="case-list">
        <button
          v-for="item in cases"
          :key="item.id"
          class="case-item"
          :class="{ active: selectedCase?.id === item.id }"
          @click="selectCase(item)"
        >
          <span class="case-title">{{ item.patientAlias }}</span>
          <span>{{ item.age }}岁 {{ item.sex }} · {{ item.imagingType }}</span>
          <strong>{{ item.urgency }}</strong>
        </button>
      </section>
    </aside>

    <section class="workspace">
      <header class="topbar">
        <div>
          <p class="eyebrow">后台管理 / 诊断流程</p>
          <h2>{{ selectedCase?.chiefComplaint || '请选择病例' }}</h2>
        </div>
        <div class="topbar-actions">
          <button class="icon-button" title="刷新病例" @click="loadData">
            <RefreshCw :size="18" />
          </button>
          <button class="primary-button" :disabled="!selectedCase || loading" @click="startDiagnosis">
            <Play :size="17" />
            {{ loading ? '分析中' : '开始诊断' }}
          </button>
          <button class="ghost-button" :disabled="!result" @click="exportReport">
            <FileDown :size="17" />
            导出报告草稿
          </button>
        </div>
      </header>

      <div class="content-grid" v-if="selectedCase">
        <section class="panel case-detail">
          <div class="section-heading">
            <ScanLine :size="18" />
            <h3>病例输入</h3>
          </div>
          <dl>
            <div>
              <dt>影像描述</dt>
              <dd>{{ selectedCase.imagingFinding }}</dd>
            </div>
            <div>
              <dt>病史</dt>
              <dd>{{ selectedCase.history.join('；') }}</dd>
            </div>
          </dl>
          <div class="lab-table">
            <div class="lab-row lab-head">
              <span>检验项</span>
              <span>结果</span>
              <span>参考</span>
            </div>
            <div class="lab-row" v-for="lab in selectedCase.labs" :key="lab.name">
              <span>{{ lab.name }}</span>
              <span :class="{ abnormal: lab.flag !== '正常' }">{{ lab.value }}</span>
              <span>{{ lab.reference }}</span>
            </div>
          </div>
          <label class="question-box">
            <span>临床问题</span>
            <textarea v-model="clinicianQuestion" rows="4" />
          </label>
        </section>

        <section class="panel workflow-panel">
          <div class="section-heading">
            <Network :size="18" />
            <h3>Agent 工作流</h3>
          </div>
          <div class="workflow">
            <article v-for="task in visibleWorkflow" :key="task.role" class="task-row">
              <div class="task-status" :class="task.status.toLowerCase()">
                <CheckCircle2 v-if="task.status === 'DONE'" :size="17" />
                <ShieldAlert v-else-if="task.status === 'WARNING'" :size="17" />
                <CircleDashed v-else :size="17" />
              </div>
              <div>
                <div class="task-head">
                  <h4>{{ roleLabel(task.role) }}</h4>
                  <span>{{ Math.round(task.confidence * 100) }}%</span>
                </div>
                <p class="objective">{{ task.objective }}</p>
                <p>{{ task.output }}</p>
              </div>
            </article>
          </div>
        </section>

        <section class="panel output-panel">
          <div class="section-heading">
            <ClipboardCheck :size="18" />
            <h3>结论与合规校验</h3>
          </div>
          <template v-if="result">
            <div class="risk-line">
              <span>风险等级</span>
              <strong>{{ result.riskLevel }}</strong>
            </div>
            <h4>辅助诊断倾向</h4>
            <p>{{ result.diagnosticImpression }}</p>
            <h4>长链推理摘要</h4>
            <p>{{ result.reasoningSummary }}</p>
            <h4>建议</h4>
            <ul>
              <li v-for="item in result.recommendations" :key="item">{{ item }}</li>
            </ul>
            <h4>缺失信息</h4>
            <ul>
              <li v-for="item in result.missingInformation" :key="item">{{ item }}</li>
            </ul>
            <p class="disclaimer">{{ result.disclaimer }}</p>
            <p class="provider">Provider: {{ result.provider }}</p>
          </template>
          <div class="empty-state" v-else>
            <Stethoscope :size="32" />
            <p>选择病例并开始诊断后，这里会显示推理摘要、风险等级和合规提示。</p>
          </div>
        </section>
      </div>

      <p class="error-line" v-if="error">{{ error }}</p>
    </section>
  </main>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import {
  Activity,
  CheckCircle2,
  CircleDashed,
  ClipboardCheck,
  FileDown,
  Network,
  Play,
  RefreshCw,
  ScanLine,
  ShieldAlert,
  Stethoscope
} from 'lucide-vue-next'
import { fetchCases, fetchIntro, runDiagnosis } from './services/api'
import type { AgentTask, CaseRecord, DiagnosisResult, ProjectIntro } from './types/diagnosis'

const cases = ref<CaseRecord[]>([])
const selectedCase = ref<CaseRecord | null>(null)
const result = ref<DiagnosisResult | null>(null)
const intro = ref<ProjectIntro | null>(null)
const clinicianQuestion = ref('请综合影像、病史和检验结果，给出辅助诊断倾向和下一步建议。')
const loading = ref(false)
const error = ref('')

const placeholders: AgentTask[] = [
  { role: 'TASK_SCHEDULER', status: 'PENDING', objective: '等待任务解析', output: '尚未启动。', confidence: 0, evidence: [] },
  { role: 'IMAGING_PREPROCESS', status: 'PENDING', objective: '等待影像预处理', output: '尚未启动。', confidence: 0, evidence: [] },
  { role: 'LESION_ANALYSIS', status: 'PENDING', objective: '等待病灶分析', output: '尚未启动。', confidence: 0, evidence: [] },
  { role: 'MEDICAL_FUSION', status: 'PENDING', objective: '等待多源信息融合', output: '尚未启动。', confidence: 0, evidence: [] },
  { role: 'COMPLIANCE_REVIEW', status: 'PENDING', objective: '等待合规校验', output: '尚未启动。', confidence: 0, evidence: [] }
]

const visibleWorkflow = computed(() => result.value?.workflow ?? placeholders)

function roleLabel(role: string) {
  const labels: Record<string, string> = {
    TASK_SCHEDULER: '任务调度 Agent',
    IMAGING_PREPROCESS: '影像预处理 Agent',
    LESION_ANALYSIS: '病灶分析 Agent',
    MEDICAL_FUSION: '多源医疗信息融合 Agent',
    COMPLIANCE_REVIEW: '合规校验 Agent'
  }
  return labels[role] ?? role
}

function selectCase(item: CaseRecord) {
  selectedCase.value = item
  result.value = null
}

async function loadData() {
  error.value = ''
  try {
    const [caseItems, projectIntro] = await Promise.all([fetchCases(), fetchIntro()])
    cases.value = caseItems
    intro.value = projectIntro
    selectedCase.value = selectedCase.value ?? caseItems[0] ?? null
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '加载数据失败'
  }
}

async function startDiagnosis() {
  if (!selectedCase.value) return
  loading.value = true
  error.value = ''
  try {
    result.value = await runDiagnosis(selectedCase.value.id, clinicianQuestion.value)
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '诊断流程运行失败'
  } finally {
    loading.value = false
  }
}

function exportReport() {
  if (!result.value) return
  const report = [
    `病例：${result.value.caseRecord.patientAlias}`,
    `风险等级：${result.value.riskLevel}`,
    `辅助诊断倾向：${result.value.diagnosticImpression}`,
    `长链推理摘要：${result.value.reasoningSummary}`,
    `建议：${result.value.recommendations.join('；')}`,
    `免责声明：${result.value.disclaimer}`
  ].join('\n')
  const blob = new Blob([report], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.download = `${result.value.id}-report.txt`
  anchor.click()
  URL.revokeObjectURL(url)
}

onMounted(loadData)
</script>

