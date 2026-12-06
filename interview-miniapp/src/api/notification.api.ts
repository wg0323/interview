import type { NotificationItem, PageResult } from '@/types/api'
import { toQuery } from '@/utils/query'
import { get, post } from '@/utils/request'

export function listMessages(query: {
  unreadOnly?: boolean
  pageNo?: number
  pageSize?: number
}): Promise<PageResult<NotificationItem>> {
  return get<PageResult<NotificationItem>>(
    `/api/app/me/messages${toQuery({ ...query })}`,
    true,
  )
}

export function readAllMessages(): Promise<void> {
  return post<void>('/api/app/me/messages/read-all')
}
