import type { CaseRecord, DiagnosisResult, ProjectIntro } from '../types/diagnosis'

const jsonHeaders = {
  'Content-Type': 'application/json'
}

async function parseResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: response.statusText }))
    throw new Error(error.message || response.statusText)
  }
  return response.json() as Promise<T>
}

export async function fetchCases(): Promise<CaseRecord[]> {
  return parseResponse<CaseRecord[]>(await fetch('/api/cases'))
}

export async function fetchIntro(): Promise<ProjectIntro> {
  return parseResponse<ProjectIntro>(await fetch('/api/intro'))
}

export async function runDiagnosis(caseId: string, clinicianQuestion: string): Promise<DiagnosisResult> {
  return parseResponse<DiagnosisResult>(
    await fetch('/api/diagnosis/run', {
      method: 'POST',
      headers: jsonHeaders,
      body: JSON.stringify({ caseId, clinicianQuestion })
    })
  )
}

export async function fetchDiagnosis(id: string): Promise<DiagnosisResult> {
  return parseResponse<DiagnosisResult>(await fetch(`/api/diagnosis/${id}`))
}

