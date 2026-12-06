import type { CommentItem, MyCommentItem, PageResult } from '@/types/api'
import { toQuery } from '@/utils/query'
import { del, get, post } from '@/utils/request'

export interface CommentCreatePayload {
  targetType: number
  targetId: string
  content: string
  parentId?: string
  correctionType?: number
}

export function listComments(
  targetType: number,
  targetId: string,
  pageNo = 1,
  pageSize = 50,
): Promise<PageResult<CommentItem>> {
  return get<PageResult<CommentItem>>(
    `/api/app/comments${toQuery({ targetType, targetId, pageNo, pageSize })}`,
  )
}

export function createComment(payload: CommentCreatePayload): Promise<string> {
  return post<string>('/api/app/comments', payload as unknown as Record<string, unknown>)
}

export function deleteComment(id: string): Promise<void> {
  return del<void>(`/api/app/comments/${encodeURIComponent(id)}`)
}

export function listMyComments(
  query: { pageNo?: number; pageSize?: number },
): Promise<PageResult<MyCommentItem>> {
  return get<PageResult<MyCommentItem>>(`/api/app/me/comments${toQuery({ ...query })}`, true)
}
