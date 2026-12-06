import { APP_CONFIG } from '@/config'
import { clearAuthStorage, getToken } from './auth-storage'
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

function isAuthPath(url: string): boolean {
  return url === '/api/app/auth/login' || url === '/api/app/auth/logout'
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

export async function request<T>(options: RequestOptions): Promise<T> {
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
  const token = getToken()
  if (token && options.auth !== false) {
    header.Authorization = `Bearer ${token}`
  }
  if (isBusinessWrite(method, options.url)) {
    header['Idempotency-Key'] = options.idempotencyKey ?? createIdempotencyKey()
    if (bodyText) {
      header['Content-Digest'] = contentDigest(bodyText)
    }
  }

  let response: UniApp.RequestSuccessCallbackResult
  try {
    response = await new Promise<UniApp.RequestSuccessCallbackResult>((resolve, reject) => {
      uni.request({
        url: `${APP_CONFIG.baseUrl}${options.url}`,
        method,
        header,
        data: bodyText || undefined,
        timeout: APP_CONFIG.timeout,
        success: resolve,
        fail: () => reject(new ApiError(-1, '网络异常，请稍后重试')),
      })
    })
  } catch (error) {
    if (error instanceof ApiError) {
      throw error
    }
    throw new ApiError(-1, '网络异常，请稍后重试')
  }

  const body = parseBody<T>(response.data)
  if (response.statusCode === 401 || body?.code === 40100) {
    clearAuthStorage()
    throw new ApiError(40100, '登录已过期，请重新进入小程序', response.statusCode)
  }
  if (!body) {
    throw new ApiError(
      response.statusCode,
      response.statusCode >= 200 && response.statusCode < 300
        ? '服务返回格式异常'
        : `服务暂不可用（${response.statusCode}）`,
      response.statusCode,
    )
  }
  if (body.code !== 0) {
    throw new ApiError(body.code, body.message || '请求失败', response.statusCode)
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
