import type {
  ExperienceCardItem,
  ExperienceDetail,
  ExperienceLikeResult,
  ExperienceSavePayload,
  MyExperienceItem,
  PageResult,
} from '@/types/api'
import { toQuery } from '@/utils/query'
import { del, get, post, put } from '@/utils/request'

export interface ExperienceQuery {
  sort?: 'latest' | 'hot'
  tagId?: string
  pageNo?: number
  pageSize?: number
}

export function listExperiences(
  query: ExperienceQuery,
): Promise<PageResult<ExperienceCardItem>> {
  return get<PageResult<ExperienceCardItem>>(
    `/api/app/experiences${toQuery({ ...query })}`,
  )
}

export function getExperienceDetail(id: string): Promise<ExperienceDetail> {
  return get<ExperienceDetail>(`/api/app/experiences/${encodeURIComponent(id)}`, true)
}

export function createExperience(payload: ExperienceSavePayload): Promise<string> {
  return post<string>('/api/app/experiences', payload as unknown as Record<string, unknown>)
}

export function updateExperience(
  id: string,
  payload: ExperienceSavePayload,
): Promise<void> {
  return put<void>(
    `/api/app/experiences/${encodeURIComponent(id)}`,
    payload as unknown as Record<string, unknown>,
  )
}

export function deleteExperience(id: string): Promise<void> {
  return del<void>(`/api/app/experiences/${encodeURIComponent(id)}`)
}

export function likeExperience(id: string): Promise<ExperienceLikeResult> {
  return post<ExperienceLikeResult>(
    `/api/app/experiences/${encodeURIComponent(id)}/like`,
  )
}

export function unlikeExperience(id: string): Promise<ExperienceLikeResult> {
  return del<ExperienceLikeResult>(
    `/api/app/experiences/${encodeURIComponent(id)}/like`,
  )
}

export function listMyExperiences(
  query: { status?: number; pageNo?: number; pageSize?: number },
): Promise<PageResult<MyExperienceItem>> {
  return get<PageResult<MyExperienceItem>>(
    `/api/app/me/experiences${toQuery({ ...query })}`,
    true,
  )
}
