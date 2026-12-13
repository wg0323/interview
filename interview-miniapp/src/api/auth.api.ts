import type { LoginResult } from '@/types/api'
import { post } from '@/utils/request'

export function login(code: string, deviceId: string): Promise<LoginResult> {
  return post<LoginResult>('/api/app/auth/login', {
    grantType: 'wechat_openid',
    code,
    deviceId,
  })
}

export function logout(refreshToken: string, deviceId: string): Promise<void> {
  return post<void>('/api/app/auth/logout', { refreshToken, deviceId })
}
