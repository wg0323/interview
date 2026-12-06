import type { AppProfile, AppUser } from '@/types/api'
import { del, get, post, put } from '@/utils/request'

export function getProfile(): Promise<AppProfile> {
  return get<AppProfile>('/api/app/me', true)
}

export function sendPhoneCode(phone: string): Promise<void> {
  return post<void>('/api/app/me/phone/code', { phone })
}

export function rebindPhone(phone: string, code: string): Promise<AppProfile> {
  return post<AppProfile>('/api/app/me/phone', { phone, code })
}

export function bindWechatPhone(code: string): Promise<AppUser> {
  return post<AppUser>('/api/app/auth/phone', { code })
}

export function updateNickname(nickname: string): Promise<AppProfile> {
  return put<AppProfile>('/api/app/me', { nickname })
}

export function deactivateAccount(): Promise<void> {
  return del<void>('/api/app/me')
}
