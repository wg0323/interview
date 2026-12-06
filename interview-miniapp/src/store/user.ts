import type { AppUser, LoginResult } from '@/types/api'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import {
  clearAuthStorage,
  getStoredUser,
  getToken,
  saveAuth,
  saveUser,
} from '@/utils/auth-storage'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const user = ref<AppUser | null>(getStoredUser())

  const isLoggedIn = computed(() => Boolean(token.value && user.value))

  function restore(): void {
    token.value = getToken()
    user.value = getStoredUser()
  }

  function setLogin(result: LoginResult): void {
    token.value = result.accessToken
    user.value = result.user
    saveAuth(result.accessToken, result.user)
  }

  function setUser(nextUser: AppUser): void {
    user.value = nextUser
    saveUser(nextUser)
  }

  function clear(): void {
    token.value = ''
    user.value = null
    clearAuthStorage()
  }

  return {
    token,
    user,
    isLoggedIn,
    restore,
    setLogin,
    setUser,
    clear,
  }
})
