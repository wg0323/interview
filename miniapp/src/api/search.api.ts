import type { PageResult, SearchExperienceItem, SearchQuestionItem } from '@/types/api'
import { toQuery } from '@/utils/query'
import { get } from '@/utils/request'

export function searchQuestions(
  keyword: string,
  pageNo: number,
  pageSize: number,
): Promise<PageResult<SearchQuestionItem>> {
  return get<PageResult<SearchQuestionItem>>(
    `/api/app/search${toQuery({ keyword, type: 'question', pageNo, pageSize })}`,
  )
}

export function searchExperiences(
  keyword: string,
  pageNo: number,
  pageSize: number,
): Promise<PageResult<SearchExperienceItem>> {
  return get<PageResult<SearchExperienceItem>>(
    `/api/app/search${toQuery({ keyword, type: 'experience', pageNo, pageSize })}`,
  )
}
