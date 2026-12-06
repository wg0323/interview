import type { LoginResult } from '@/types/api'
import { post } from '@/utils/request'

export function login(code: string): Promise<LoginResult> {
  return post<LoginResult>('/api/app/auth/login', { code })
}

export function logout(): Promise<void> {
  return post<void>('/api/app/auth/logout')
}
