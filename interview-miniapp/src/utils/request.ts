import { APP_CONFIG } from '@/config'
import { useUserStore } from '@/store/user'
import {
  getDeviceId,
  getRefreshToken,
  getToken,
  saveSession,
} from './auth-storage'
import { contentDigest, createIdempotencyKey } from './idempotency'

export class ApiError extends Error {
  readonly code: number
  readonly statusCode: number

  constructor(code: number, message: string, statusCode = 0) {
    super(message)
    this.name = 'ApiError'
    this.code = code
    this.statusCode = statusCode
  }
}

type HttpMethod = 'GET' | 'POST' | 'PUT' | 'DELETE'

interface RequestOptions {
  url: string
  method?: HttpMethod
  data?: Record<string, unknown> | unknown[] | string
  auth?: boolean
  idempotencyKey?: string
  header?: Record<string, string>
}

interface ResultBody<T> {
  code: number
  message: string
  data: T
}

interface RawResponse<T> {
  statusCode: number
  body: ResultBody<T> | null
}

interface RefreshedTokens {
  accessToken: string
  refreshToken: string
}

function isAuthPath(url: string): boolean {
  return (
    url === '/api/app/auth/login' ||
    url === '/api/app/auth/logout' ||
    url === '/api/app/auth/refresh'
  )
}

function isBusinessWrite(method: HttpMethod, url: string): boolean {
  return method !== 'GET' && method !== 'DELETE' && !isAuthPath(url)
}

function parseBody<T>(raw: unknown): ResultBody<T> | null {
  if (raw == null) {
    return null
  }
  if (typeof raw === 'string') {
    try {
      return JSON.parse(raw) as ResultBody<T>
    } catch {
      return null
    }
  }
  if (typeof raw === 'object') {
    return raw as ResultBody<T>
  }
  return null
}

function sendOnce<T>(options: RequestOptions, token: string): Promise<RawResponse<T>> {
  const method = options.method ?? 'GET'
  const bodyText =
    options.data === undefined
      ? ''
      : typeof options.data === 'string'
        ? options.data
        : JSON.stringify(options.data)

  const header: Record<string, string> = { ...(options.header ?? {}) }
  if (bodyText) {
    header['Content-Type'] = 'application/json'
  }
  if (token && options.auth !== false) {
    header.Authorization = `Bearer ${token}`
  }
  if (isBusinessWrite(method, options.url)) {
    header['Idempotency-Key'] = options.idempotencyKey ?? createIdempotencyKey()
    if (bodyText) {
      header['Content-Digest'] = contentDigest(bodyText)
    }
  }

  return new Promise<RawResponse<T>>((resolve, reject) => {
    uni.request({
      url: `${APP_CONFIG.baseUrl}${options.url}`,
      method,
      header,
      data: bodyText || undefined,
      timeout: APP_CONFIG.timeout,
      success: (response) => {
        resolve({
          statusCode: response.statusCode,
          body: parseBody<T>(response.data),
        })
      },
      fail: () => reject(new ApiError(-1, '网络异常，请稍后重试')),
    })
  }).catch((error: unknown) => {
    if (error instanceof ApiError) {
      throw error
    }
    throw new ApiError(-1, '网络异常，请稍后重试')
  })
}

let refreshPromise: Promise<boolean> | null = null

/** 用 refresh token 换新的一对令牌；直连避免与请求封装互相依赖 */
export function refreshSession(): Promise<boolean> {
  const refreshToken = getRefreshToken()
  if (!refreshToken) {
    return Promise.resolve(false)
  }
  if (refreshPromise) {
    return refreshPromise
  }
  refreshPromise = new Promise<boolean>((resolve) => {
    uni.request({
      url: `${APP_CONFIG.baseUrl}/api/app/auth/refresh`,
      method: 'POST',
      header: { 'Content-Type': 'application/json' },
      data: JSON.stringify({ refreshToken, deviceId: getDeviceId() }),
      timeout: APP_CONFIG.timeout,
      success: (response) => {
        const body = parseBody<RefreshedTokens>(response.data)
        if (response.statusCode === 200 && body?.code === 0 && body.data?.accessToken) {
          saveSession(body.data.accessToken, body.data.refreshToken)
          resolve(true)
          return
        }
        resolve(false)
      },
      fail: () => resolve(false),
    })
  })
  refreshPromise.finally(() => {
    refreshPromise = null
  })
  return refreshPromise
}

export async function request<T>(options: RequestOptions): Promise<T> {
  const authRequest = isAuthPath(options.url)
  let result = await sendOnce<T>(options, getToken())
  const unauthorized = result.statusCode === 401 || result.body?.code === 40100
  if (unauthorized && !authRequest && options.auth !== false) {
    if (await refreshSession()) {
      result = await sendOnce<T>(options, getToken())
    }
  }

  const body = result.body
  if (!authRequest && (result.statusCode === 401 || body?.code === 40100)) {
    // 同时清 Pinia，否则内存里残留的 token/user 会让 ensureLogin 认为仍登录
    useUserStore().clear()
    throw new ApiError(40100, '登录已过期，请重新进入小程序', result.statusCode)
  }
  if (!body) {
    throw new ApiError(
      result.statusCode,
      result.statusCode >= 200 && result.statusCode < 300
        ? '服务返回格式异常'
        : `服务暂不可用（${result.statusCode}）`,
      result.statusCode,
    )
  }
  if (body.code !== 0) {
    throw new ApiError(body.code, body.message || '请求失败', result.statusCode)
  }
  return body.data
}

export function get<T>(url: string, auth = false): Promise<T> {
  return request<T>({ url, method: 'GET', auth })
}

export function post<T>(
  url: string,
  data?: Record<string, unknown> | unknown[] | string,
  idempotencyKey?: string,
): Promise<T> {
  return request<T>({ url, method: 'POST', data, idempotencyKey })
}

export function put<T>(
  url: string,
  data?: Record<string, unknown> | unknown[] | string,
  idempotencyKey?: string,
): Promise<T> {
  return request<T>({ url, method: 'PUT', data, idempotencyKey })
}

export function del<T>(url: string): Promise<T> {
  return request<T>({ url, method: 'DELETE' })
}
