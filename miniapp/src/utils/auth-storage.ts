import type { AppUser } from '@/types/api'

const TOKEN_KEY = 'interview_access_token'
const USER_KEY = 'interview_user'

export function getToken(): string {
  return (uni.getStorageSync(TOKEN_KEY) as string) || ''
}

export function getStoredUser(): AppUser | null {
  const value = uni.getStorageSync(USER_KEY) as AppUser | null
  return value && value.id ? value : null
}

export function saveToken(token: string): void {
  uni.setStorageSync(TOKEN_KEY, token)
}

export function saveUser(user: AppUser): void {
  uni.setStorageSync(USER_KEY, user)
}

export function saveAuth(token: string, user: AppUser): void {
  saveToken(token)
  saveUser(user)
}

export function clearAuthStorage(): void {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(USER_KEY)
}
