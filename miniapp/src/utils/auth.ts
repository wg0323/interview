import { login } from '@/api/auth.api'
import { useUserStore } from '@/store/user'
import { logger } from './logger'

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

async function doLogin(): Promise<void> {
  const code = await getWxCode()
  const result = await login(code)
  useUserStore().setLogin(result)
  logger.info('silent login success')
}

export function ensureLogin(): Promise<void> {
  const store = useUserStore()
  if (store.token && store.user) {
    return Promise.resolve()
  }
  if (loginPromise) {
    return loginPromise
  }
  loginPromise = doLogin().finally(() => {
    loginPromise = null
  })
  return loginPromise
}
