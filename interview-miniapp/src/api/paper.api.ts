import type { PaperDetail } from '@/types/api'
import { get, post } from '@/utils/request'

export function generatePaper(categoryIds: string[], count: number): Promise<PaperDetail> {
  return post<PaperDetail>('/api/app/papers', { categoryIds, count })
}

export function getPaper(id: string): Promise<PaperDetail> {
  return get<PaperDetail>(`/api/app/papers/${encodeURIComponent(id)}`)
}
