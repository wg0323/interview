import type { AppUser, PresignResult } from '@/types/api'
import { post } from '@/utils/request'

export function presignAvatar(contentType: string): Promise<PresignResult> {
  return post<PresignResult>('/api/app/me/avatar/presign', { contentType })
}

export function bindAvatar(objectKey: string): Promise<AppUser> {
  return post<AppUser>('/api/app/me/avatar', { objectKey })
}
