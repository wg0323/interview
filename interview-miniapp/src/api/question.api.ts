import type { PageResult, QuestionDetail, QuestionListItem } from '@/types/api'
import { toQuery } from '@/utils/query'
import { get } from '@/utils/request'

export interface QuestionQuery {
  pageNo?: number
  pageSize?: number
  categoryId?: string
  tagId?: string
  difficulty?: number
  type?: number
  sort?: 'default' | 'latest'
}

export function pageQuestions(query: QuestionQuery): Promise<PageResult<QuestionListItem>> {
  return get<PageResult<QuestionListItem>>(`/api/app/questions${toQuery({ ...query })}`)
}

export function getQuestionDetail(id: string): Promise<QuestionDetail> {
  return get<QuestionDetail>(`/api/app/questions/${encodeURIComponent(id)}`)
}
