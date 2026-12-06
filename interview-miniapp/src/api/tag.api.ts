import type { TagItem } from '@/types/api'
import { get } from '@/utils/request'

export function listTags(): Promise<TagItem[]> {
  return get<TagItem[]>('/api/app/tags')
}
