import type { AppUser } from '@/types/api'

const TOKEN_KEY = 'interview_access_token'
const REFRESH_TOKEN_KEY = 'interview_refresh_token'
const USER_KEY = 'interview_user'
const DEVICE_KEY = 'interview_device_id'

export function getToken(): string {
  return (uni.getStorageSync(TOKEN_KEY) as string) || ''
}

export function getRefreshToken(): string {
  return (uni.getStorageSync(REFRESH_TOKEN_KEY) as string) || ''
}

export function getStoredUser(): AppUser | null {
  const value = uni.getStorageSync(USER_KEY) as AppUser | null
  return value && value.id ? value : null
}

export function saveUser(user: AppUser): void {
  uni.setStorageSync(USER_KEY, user)
}

/** body 模式登录与刷新都必须带同一个 deviceId */
export function saveSession(accessToken: string, refreshToken: string): void {
  uni.setStorageSync(TOKEN_KEY, accessToken)
  if (refreshToken) {
    uni.setStorageSync(REFRESH_TOKEN_KEY, refreshToken)
  }
}

/** 设备标识一次生成、长期复用，需满足 starter 的 8~64 位 [A-Za-z0-9_-] 约束 */
export function getDeviceId(): string {
  let deviceId = uni.getStorageSync(DEVICE_KEY) as string
  if (!deviceId) {
    deviceId = `mp-${Date.now().toString(36)}${Math.random().toString(36).slice(2, 10)}`
    uni.setStorageSync(DEVICE_KEY, deviceId)
  }
  return deviceId
}

export function clearAuthStorage(): void {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(REFRESH_TOKEN_KEY)
  uni.removeStorageSync(USER_KEY)
}
