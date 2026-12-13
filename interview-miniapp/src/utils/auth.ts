import { login } from '@/api/auth.api'
import { getProfile } from '@/api/user.api'
import { useUserStore } from '@/store/user'
import { getDeviceId } from './auth-storage'
import { logger } from './logger'
import { refreshSession } from './request'

let loginPromise: Promise<void> | null = null

function getWxCode(): Promise<string> {
  return new Promise<string>((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: (result) => {
        if (result.code) {
          resolve(result.code)
          return
        }
        reject(new Error('未获取到微信登录 code'))
      },
      fail: () => reject(new Error('微信登录失败')),
    })
  })
}

/** 登录/刷新后补齐昵称、头像与手机号绑定状态 */
async function fillProfile(): Promise<void> {
  try {
    const profile = await getProfile()
    useUserStore().setUser(profile)
  } catch (error: unknown) {
    logger.warn('load profile failed', error)
  }
}

async function doLogin(): Promise<void> {
  const code = await getWxCode()
  const result = await login(code, getDeviceId())
  useUserStore().setLogin(result)
  await fillProfile()
  logger.info('silent login success')
}

async function doEnsureLogin(): Promise<void> {
  const store = useUserStore()
  if (store.refreshToken && (await refreshSession())) {
    store.restore()
    await fillProfile()
    return
  }
  await doLogin()
}

export function ensureLogin(): Promise<void> {
  const store = useUserStore()
  if (store.token && store.user) {
    return Promise.resolve()
  }
  if (loginPromise) {
    return loginPromise
  }
  loginPromise = doEnsureLogin().finally(() => {
    loginPromise = null
  })
  return loginPromise
}
