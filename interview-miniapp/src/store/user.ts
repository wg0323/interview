import type { AppUser, LoginResult } from '@/types/api'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import {
  clearAuthStorage,
  getRefreshToken,
  getStoredUser,
  getToken,
  saveSession,
  saveUser,
} from '@/utils/auth-storage'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const refreshToken = ref(getRefreshToken())
  const user = ref<AppUser | null>(getStoredUser())

  const isLoggedIn = computed(() => Boolean(token.value && user.value))

  function restore(): void {
    token.value = getToken()
    refreshToken.value = getRefreshToken()
    user.value = getStoredUser()
  }

  /** 登录响应只有身份摘要，昵称/头像/绑定状态由 /api/app/me 补齐 */
  function setLogin(result: LoginResult): void {
    token.value = result.accessToken
    refreshToken.value = result.refreshToken
    user.value = {
      id: result.user.id,
      nickname: result.user.displayName,
      avatarUrl: '',
      phoneBound: false,
    }
    saveSession(result.accessToken, result.refreshToken)
    saveUser(user.value)
  }

  function setUser(nextUser: AppUser): void {
    user.value = nextUser
    saveUser(nextUser)
  }

  function clear(): void {
    token.value = ''
    refreshToken.value = ''
    user.value = null
    clearAuthStorage()
  }

  return {
    token,
    refreshToken,
    user,
    isLoggedIn,
    restore,
    setLogin,
    setUser,
    clear,
  }
})
