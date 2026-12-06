import { post } from '@/utils/request'

export interface ReportPayload {
  targetType: number
  targetId: string
  reasonType: number
  reasonText?: string
}

export function createReport(payload: ReportPayload): Promise<string> {
  return post<string>('/api/app/reports', payload as unknown as Record<string, unknown>)
}
