export type LabResult = {
  name: string
  value: string
  reference: string
  flag: string
}

export type CaseRecord = {
  id: string
  patientAlias: string
  age: number
  sex: string
  chiefComplaint: string
  imagingType: string
  imagingFinding: string
  history: string[]
  labs: LabResult[]
  urgency: string
}

export type AgentTask = {
  role: string
  status: 'PENDING' | 'RUNNING' | 'DONE' | 'WARNING'
  objective: string
  output: string
  confidence: number
  evidence: string[]
}

export type DiagnosisResult = {
  id: string
  caseRecord: CaseRecord
  provider: string
  createdAt: string
  workflow: AgentTask[]
  reasoningSummary: string
  diagnosticImpression: string
  riskLevel: string
  recommendations: string[]
  missingInformation: string[]
  disclaimer: string
}

export type ProjectIntro = {
  painPoint: string
  coreFlow: string
}

