import type { CategoryItem } from '@/types/api'
import { get } from '@/utils/request'

export function listCategories(scope: 'home' | 'all'): Promise<CategoryItem[]> {
  return get<CategoryItem[]>(`/api/app/categories?scope=${scope}`)
}
